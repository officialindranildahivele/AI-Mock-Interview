jest.mock("../services/aiProvider", () => ({
  generateText: jest.fn(),
}));

const {
  generateText,
} = require("../services/aiProvider");
const {
  generateQuestions,
} = require("../services/geminiService");

describe("generateQuestions", () => {
  test("propagates generation failures instead of returning canned questions", async () => {
    const providerError = new Error(
      "No AI provider is configured"
    );
    generateText.mockRejectedValue(providerError);

    await expect(
      generateQuestions(
        "Backend Engineer",
        2,
        "Node.js and PostgreSQL"
      )
    ).rejects.toBe(providerError);
  });
});
