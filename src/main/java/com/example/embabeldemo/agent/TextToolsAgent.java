package com.example.embabeldemo.agent;

import com.embabel.agent.api.annotation.Action;
import com.embabel.agent.api.annotation.Agent;
import com.embabel.agent.api.annotation.AchievesGoal;
import com.embabel.agent.api.common.OperationContext;
import com.embabel.agent.domain.io.UserInput;
import com.example.embabeldemo.domain.TextAnalysis;
import com.example.embabeldemo.domain.TextSummary;

@Agent(name = "text-tools-agent", description = "Agent that analyzes and summarizes text")
public class TextToolsAgent {

    @Action
    public TextAnalysis analyze(UserInput userInput, OperationContext context) {
        String prompt = String.format("""
                Analyze the following text.
                Return JSON with fields: originalText, wordCount, keyPhrases.

                Text: %s
                """, userInput.getContent().trim());
        return context.ai().withLlm("gpt-4.1-mini").createObject(prompt, TextAnalysis.class);
    }

    @Action
    @AchievesGoal(description = "Summarize text after analysis")
    public TextSummary summarize(TextAnalysis analysis, OperationContext context) {
        String prompt = String.format("""
                Summarize this text in 2–4 sentences.

                Text: %s
                Key phrases: %s
                """, analysis.originalText(), String.join(", ", analysis.keyPhrases()));
        String summary = context.ai().withLlm("gpt-4.1-mini").generateText(prompt);
        return new TextSummary(analysis.originalText(), summary.trim());
    }
}
