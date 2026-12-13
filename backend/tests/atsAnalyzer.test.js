const {
  analyzeResumeText,
} = require("../services/atsAnalyzer");

describe("analyzeResumeText", () => {
  test("finds case-insensitive skills and resume sections", () => {
    const result = analyzeResumeText(
      "EXPERIENCE building React and Node.js projects. EDUCATION. SKILLS: PostgreSQL and REST API."
    );

    expect(result.skillsFound).toEqual(
      expect.arrayContaining(["react", "node", "postgresql", "rest"])
    );
    expect(result.sectionsFound).toEqual(
      expect.arrayContaining(["experience", "education", "skills"])
    );
    expect(result.atsScore).toBeGreaterThan(0);
    expect(result.atsScore).toBeLessThanOrEqual(100);
  });
});
