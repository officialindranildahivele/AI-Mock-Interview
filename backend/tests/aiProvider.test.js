jest.mock("axios", () => ({
  post: jest.fn(),
}));

const axios = require("axios");
const {
  generateText,
} = require("../services/aiProvider");

describe("OpenAI text generation", () => {
  const originalEnvironment = {
    AI_PROVIDER: process.env.AI_PROVIDER,
    OPENAI_API_KEY: process.env.OPENAI_API_KEY,
    OPENAI_MODEL: process.env.OPENAI_MODEL,
    OPENAI_QUESTION_MODEL:
      process.env.OPENAI_QUESTION_MODEL,
    OPENROUTER_API_KEY:
      process.env.OPENROUTER_API_KEY,
    GEMINI_API_KEY: process.env.GEMINI_API_KEY,
    DEEPSEEK_API_KEY:
      process.env.DEEPSEEK_API_KEY,
  };

  beforeEach(() => {
    process.env.AI_PROVIDER = "auto";
    process.env.OPENAI_API_KEY = "test-openai-key";
    delete process.env.OPENAI_MODEL;
    delete process.env.OPENAI_QUESTION_MODEL;
    delete process.env.OPENROUTER_API_KEY;
    delete process.env.GEMINI_API_KEY;
    delete process.env.DEEPSEEK_API_KEY;
    axios.post.mockReset();
  });

  afterAll(() => {
    for (const [name, value] of Object.entries(originalEnvironment)) {
      if (value === undefined) {
        delete process.env[name];
      } else {
        process.env[name] = value;
      }
    }
  });

  test("auto-selects OpenAI and uses its default model when it is the configured provider", async () => {
    axios.post.mockResolvedValue({
      data: {
        choices: [
          {
            message: {
              content: '["How do you design a REST API?"]',
            },
          },
        ],
      },
    });

    const result = await generateText({
      prompt: "Generate a question",
      purpose: "question",
      temperature: 0.3,
    });

    expect(result).toEqual({
      provider: "openai",
      model: "gpt-4o-mini",
      text: '["How do you design a REST API?"]',
    });
    expect(axios.post).toHaveBeenCalledWith(
      "https://api.openai.com/v1/chat/completions",
      {
        model: "gpt-4o-mini",
        messages: [
          {
            role: "user",
            content: "Generate a question",
          },
        ],
        temperature: 0.3,
      },
      {
        headers: {
          Authorization: "Bearer test-openai-key",
          "Content-Type": "application/json",
        },
      }
    );
  });

  test("propagates provider failures rather than hiding them", async () => {
    const providerError = new Error(
      "OpenAI request failed"
    );
    axios.post.mockRejectedValue(providerError);
    const consoleError = jest
      .spyOn(console, "error")
      .mockImplementation(() => {});

    await expect(
      generateText({
        prompt: "Generate a question",
        purpose: "question",
      })
    ).rejects.toBe(providerError);

    consoleError.mockRestore();
  });
});
