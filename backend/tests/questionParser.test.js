const {
  parseQuestionList,
} = require("../services/questionParser");

describe("parseQuestionList", () => {
  test("parses fenced JSON and normalizes question objects", () => {
    const questions = parseQuestionList(
      '```json\n{"questions":[{"text":"  How do you test an API?  "},"What is a database index?"]}\n```',
      { limit: 2, fallbackQuestions: [] }
    );

    expect(questions).toEqual([
      "How do you test an API?",
      "What is a database index?",
    ]);
  });

  test("parses numbered question lines and removes duplicates", () => {
    const questions = parseQuestionList(
      [
        "1. Explain how you handle API errors.",
        "2. Explain how you handle API errors.",
        "3. How do you validate user input?",
      ].join("\n"),
      { limit: 2, fallbackQuestions: [] }
    );

    expect(questions).toEqual([
      "Explain how you handle API errors.",
      "How do you validate user input?",
    ]);
  });

  test("uses the supplied fallback when the response has no questions", () => {
    const questions = parseQuestionList("", {
      limit: 1,
      fallbackQuestions: ["Tell me about a project you built."],
    });

    expect(questions).toEqual([
      "Tell me about a project you built.",
    ]);
  });
});
