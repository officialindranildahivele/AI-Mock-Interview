const {
  generateText,
} = require("./aiProvider");

const generateQuestions = async (
  role,
  experience,
  techStack,
  company
) => {
  const companyInstruction = company
    ? `
Company style: ${company}
Match the interview pattern, difficulty, and emphasis commonly expected for this company.
`
    : "";

  const prompt = `
Generate 10 interview questions.

Role: ${role}
Experience: ${experience} years
Skills: ${techStack}
${companyInstruction}

Return ONLY a valid JSON array of strings.
Do not return an object.
No markdown.

Example:
[
  "Question 1",
  "Question 2"
]
`;

  const response =
    await generateText({
      prompt,
      purpose: "question",
      temperature: 0.3,
    });

  return response.text;
};

module.exports = {
  generateQuestions,
};
