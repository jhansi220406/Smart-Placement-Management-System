
package com.placement.resume;

import org.springframework.stereotype.Service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

@Service
public class GeminiAIService {

    public String analyzeResume(String resumeText) {

        // Connect to Gemini using GOOGLE_API_KEY
        Client client = new Client();

        // Prepare instructions for Gemini
        String prompt = """
                You are an expert technical resume analyzer.

                Analyze the following student resume.

                Provide the analysis in these sections:

                1. Technical Skills
                2. Programming Languages
                3. Frameworks and Technologies
                4. Projects Analysis
                5. Strengths
                6. Missing or Weak Skills
                7. Suggestions for Improvement
                8. Overall Resume Feedback

                Be honest and constructive.
                Do not invent qualifications or experience.
                Do not repeat personal contact information.

                Resume:
                """ + resumeText;

        // Send the prompt to Gemini
        GenerateContentResponse response =client.models.generateContent("gemini-3.5-flash-lite",prompt,null);

        // Return AI-generated response
        return response.text();
    }
}
