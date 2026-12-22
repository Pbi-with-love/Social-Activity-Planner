# Acceptance criteria formats for JUnit/MockMvc-testable REST features
Question: Which criteria format (EARS, Given/When/Then, Example Mapping rule+examples, plain input->result) best suits backend REST features turned directly into JUnit tests?

- EARS templates (stated, Wikipedia summary; original Mavin RE'09 paper not opened): ubiquitous "THE <system> SHALL <response>", event-driven "WHEN <trigger>, the <system> SHALL <response>", state-driven "WHILE <pre>, ...", optional "WHERE <feature>, ...", unwanted "IF <trigger>, THEN the <system> SHALL <response>". Weaknesses stated: more than three preconditions gives unwieldy sentences; decision tables and state machines are better expressed in their own notation. https://en.wikipedia.org/wiki/Easy_Approach_to_Requirements_Syntax
- Example Mapping (stated, Matt Wynne, Cucumber blog, 2015-12-08): blue cards hold rules, green cards hold examples under the rule they illustrate, red cards hold questions nobody in the room can answer. Stop when scope is clear or the ~25-minute time-box ends; many rules suggest the story is too big. https://cucumber.io/blog/bdd/example-mapping-introduction/
- Test-design techniques (ISTQB names only, from search snippets; syllabus not opened): equivalence partitioning, boundary value analysis, decision tables (one test per rule as coverage minimum), state transition testing. https://istqb.org/wp-content/uploads/2025/10/Boundary-Value-Analysis-white-paper.pdf (not opened; cited from search result only)
- No evidence found on which format works better with LLMs; no source was opened for this.
- Inference (not stated by sources): EARS "WHEN/IF ... THEN ... SHALL" maps to one MockMvc test per sentence; Example Mapping examples map to parameterized tests; boundary, role-matrix and state rows are the gaps a criterion list usually misses.

Recommendation: Write each criterion as an EARS-style rule (WHEN/IF ... THEN the API SHALL ...) with one concrete input -> status/body example beneath it, then add boundary, role-matrix and state-transition rows from ISTQB techniques.

Not verified: Mavin's original paper and EARS "complex" and "optional" wording from the primary source; the ISTQB syllabus text; any empirical study comparing formats for LLM-generated tests; Gherkin/Cucumber docs for Given/When/Then weaknesses.
