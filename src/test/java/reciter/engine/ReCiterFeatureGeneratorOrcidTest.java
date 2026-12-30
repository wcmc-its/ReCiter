package reciter.engine;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

import org.junit.Test;

import reciter.api.parameters.UseGoldStandard;
import reciter.engine.analysis.ReCiterArticleFeature;
import reciter.engine.analysis.ReCiterFeature;
import reciter.model.article.ReCiterArticle;
import reciter.model.article.ReCiterArticleAuthors;
import reciter.model.article.ReCiterAuthor;
import reciter.model.identity.AuthorName;
import reciter.model.identity.Identity;

public class ReCiterFeatureGeneratorOrcidTest {

	private static String match(String raw) {
		Matcher matcher = ReCiterFeatureGenerator.ORCID_PATTERN.matcher(raw);
		return matcher.find() ? matcher.group() : null;
	}

	// Both iDs are the examples in ORCID's documentation.
	@Test
	public void keepsAnIdThatEndsInX() {
		assertEquals("0000-0002-1694-233X", match("0000-0002-1694-233X"));
		assertEquals("0000-0002-1694-233X", match("https://orcid.org/0000-0002-1694-233X"));
	}

	@Test
	public void keepsAnIdThatEndsInADigit() {
		assertEquals("0000-0002-1825-0097", match("http://orcid.org/0000-0002-1825-0097"));
	}

	@Test
	public void skipsAnIdWithoutItsCheckCharacter() {
		assertEquals(null, match("0000-0002-1694-233"));
	}

	private static final String OWN = "0000-0002-1825-0097";
	private static final String OTHER = "0000-0002-1694-233X";

	private static ReCiterArticle article(long pmid, double score, int goldStandard, String... bylineOrcids) {
		ReCiterArticle article = new ReCiterArticle(pmid);
		article.setAuthorshipLikelihoodScore(score);
		article.setGoldStandard(goldStandard);
		ReCiterArticleAuthors authors = new ReCiterArticleAuthors();
		for (String orcid : bylineOrcids) {
			ReCiterAuthor author = new ReCiterAuthor(new AuthorName("Josiah", null, "Carberry"), null);
			author.setOrcid(orcid);
			authors.addAuthor(author);
		}
		article.setArticleCoAuthors(authors);
		return article;
	}

	private static ReCiterFeature compute(UseGoldStandard mode, String identityOrcid, ReCiterArticle... articles) {
		Identity identity = new Identity();
		identity.setUid("test1001");
		identity.setOrcid(identityOrcid);
		return new ReCiterFeatureGenerator().computeFeatures(mode, 30, 0, Arrays.asList(articles),
				new ArrayList<>(), new ArrayList<>(), identity);
	}

	private static List<Long> pmids(ReCiterFeature feature) {
		return feature.getReCiterArticleFeatures().stream().map(ReCiterArticleFeature::getPmid).collect(Collectors.toList());
	}

	@Test
	public void keepsLowScoringArticlesWithThePersonsOwnId() {
		ReCiterFeature feature = compute(UseGoldStandard.AS_EVIDENCE, OWN,
				article(1, 50, 0, (String) null),
				article(2, 5, 1, (String) null),
				article(3, 5, -1, (String) null),
				article(4, 5, 0, OTHER, "http://orcid.org/" + OWN),
				article(5, 5, 0, OTHER),
				article(6, 5, 0, (String) null),
				article(7, 50, 0, OWN));
		assertEquals(Arrays.asList(1L, 7L, 2L, 3L, 4L), pmids(feature));
		// Article 4 is stored but is not a suggestion, so the counts are what they were without it.
		assertEquals(4, feature.getCountSuggestedArticles());
		assertEquals(2, feature.getCountPendingArticles());
	}

	@Test
	public void anUnsetIdentityIdNeverMatches() {
		for (String unset : new String[] { null, "", " ", "NOT SET" }) {
			ReCiterFeature feature = compute(UseGoldStandard.AS_EVIDENCE, unset,
					article(1, 5, 0, (String) null), article(2, 5, 0, ""), article(3, 5, 0, "NOT SET"));
			assertEquals(Collections.emptyList(), pmids(feature));
		}
	}

	@Test
	public void testingModeIgnoresTheId() {
		assertEquals(Collections.emptyList(),
				pmids(compute(UseGoldStandard.FOR_TESTING_ONLY, OWN, article(1, 5, 0, OWN))));
	}
}
