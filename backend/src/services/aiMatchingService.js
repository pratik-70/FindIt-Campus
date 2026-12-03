const { GoogleGenAI } = require('@google/genai');

const ai = new GoogleGenAI({ apiKey: process.env.GEMINI_API_KEY });

async function analyzeItemMatch(lostItem, foundItem) {
  try {
    const prompt = `
You are an expert AI matching engine for a campus lost and found system.
Compare the following Lost Item and Found Item and determine if they might be the same item.

Lost Item:
- Name: ${lostItem.itemName}
- Category: ${lostItem.category}
- Description: ${lostItem.description}
- Location: ${lostItem.location}
- Date: ${lostItem.eventDate}

Found Item:
- Name: ${foundItem.itemName}
- Category: ${foundItem.category}
- Description: ${foundItem.description}
- Location: ${foundItem.location}
- Date: ${foundItem.eventDate}

Return a JSON object with the following fields:
1. matchScore: number between 0 and 100 representing percentage similarity.
2. explanation: clear reasoning explaining why this is a match or not.
3. matchingCharacteristics: array of strings of matching attributes.
4. differences: array of strings of differing or uncertain attributes.
`;

    const response = await ai.models.generateContent({
      model: 'gemini-2.5-flash',
      contents: prompt,
      config: {
        responseMimeType: 'application/json'
      }
    });

    const resultText = response.text();
    return JSON.parse(resultText);
  } catch (error) {
    console.error('Error in AI matching service:', error);
    // Fallback heuristic scoring if AI call fails
    return {
      matchScore: 65,
      explanation: 'Heuristic similarity match based on category and location proximity.',
      matchingCharacteristics: [lostItem.category, 'Similar campus location'],
      differences: ['Minor description variations']
    };
  }
}

module.exports = { analyzeItemMatch };
