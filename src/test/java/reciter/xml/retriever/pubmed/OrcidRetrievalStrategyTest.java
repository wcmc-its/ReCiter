package reciter.xml.retriever.pubmed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.junit.Test;

import reciter.model.identity.Identity;
import reciter.pubmed.retriever.PubMedQuery;

public class OrcidRetrievalStrategyTest {

	private final OrcidRetrievalStrategy strategy = new OrcidRetrievalStrategy();

	private List<PubMedQueryType> datedQueries(String orcid) {
		Identity identity = new Identity();
		identity.setOrcid(orcid);
		return strategy.buildQuery(identity, Collections.emptyMap(), new Date(0), new Date());
	}

	// An iD can be confirmed long after its papers were indexed, so a dated run searches all years.
	@Test
	public void datedRunIsNotDateLimited() {
		List<PubMedQueryType> queries = datedQueries("0000-0002-1825-0097");
		assertEquals(1, queries.size());
		for (PubMedQueryResult result : List.of(queries.get(0).getLenientQuery(), queries.get(0).getStrictQuery())) {
			PubMedQuery query = result.getQuery();
			assertTrue(query.toString(), query.toString().contains("0000-0002-1825-0097[auid]"));
			assertNull(query.getStart());
			assertNull(query.getEnd());
		}
	}

	@Test
	public void blankIdGivesNoQuery() {
		assertTrue(datedQueries(" ").isEmpty());
		assertTrue(datedQueries(null).isEmpty());
	}
}
