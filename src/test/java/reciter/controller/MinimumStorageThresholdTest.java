package reciter.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import reciter.engine.analysis.ReCiterArticleAuthorFeature;
import reciter.engine.analysis.ReCiterArticleFeature;
import reciter.engine.analysis.ReCiterArticleFeature.PublicationFeedback;
import reciter.engine.analysis.ReCiterFeature;

/** The storage filter for requests below the minimum storage threshold. */
class MinimumStorageThresholdTest {

	private static final String OWN = "0000-0002-1825-0097";

	private static ReCiterArticleFeature article(long pmid, double score, PublicationFeedback assertion, String bylineOrcid) {
		ReCiterArticleAuthorFeature author = new ReCiterArticleAuthorFeature();
		author.setOrcid(bylineOrcid);
		ReCiterArticleFeature article = new ReCiterArticleFeature();
		article.setPmid(pmid);
		article.setAuthorshipLikelihoodScore(score);
		article.setUserAssertion(assertion);
		article.setReCiterArticleAuthorFeatures(List.of(author));
		return article;
	}

	@Test
	void keepsTheOwnIdBelowTheThresholdWithoutCountingIt() {
		ReCiterFeature feature = new ReCiterFeature();
		feature.setReCiterArticleFeatures(List.of(
				article(1, 50, PublicationFeedback.NULL, null),
				article(2, 5, PublicationFeedback.ACCEPTED, null),
				article(3, 5, PublicationFeedback.REJECTED, OWN),
				article(4, 5, PublicationFeedback.NULL, OWN),
				article(5, 5, PublicationFeedback.NULL, "0000-0002-1694-233X"),
				article(6, 5, PublicationFeedback.NULL, null)));

		// The engine counted every undecided article before the filter ran.
		feature.setCountPendingArticles(4);

		ReCiterController.enforceMinimumStorageThreshold(feature, 30, OWN);

		assertEquals(List.of(1L, 2L, 3L, 4L), feature.getReCiterArticleFeatures().stream()
				.map(ReCiterArticleFeature::getPmid).collect(Collectors.toList()));
		assertEquals(3, feature.getCountSuggestedArticles());
		assertEquals(1, feature.getCountPendingArticles());
	}
}
