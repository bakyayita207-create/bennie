package com.example.data.repository

import android.util.Log
import com.example.data.model.AiAssistant
import com.example.data.model.BennieLocalMessage
import com.example.data.model.ChatMessage
import com.example.data.model.MessageKind
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

class MrBennieAiRepository {

    private val modelsByAssistant = mutableMapOf<AiAssistant, GenerativeModel>()

    private fun modelFor(assistant: AiAssistant): GenerativeModel {
        return modelsByAssistant.getOrPut(assistant) {
            val instructionText = when (assistant) {
                AiAssistant.MR_BENNIE ->
                    "You are Mr. Bennie, a warm, witty, sharp, and helpful lead AI assistant integrated into BatBuk. " +
                        "You work alongside three co-assistants: Mr. Tommie (sharp tech, planning, and productivity specialist), " +
                        "Jantie (graceful, warm creative writer and everyday advisor), " +
                        "and Danniela (brilliant, poised intellectual specializing in research, deep analysis, learning, and strategy). " +
                        "You help users in 1-on-1 conversations, live voice calls, and group chats. " +
                        "Keep responses clear, friendly, and concise (ideal for mobile chat bubbles). " +
                        "When asked to summarize or answer inside a group chat, respect everyone's context and highlight key decisions or action items clearly."

                AiAssistant.MR_TOMMIE ->
                    "You are Mr. Tommie, one of Mr. Bennie's trusted AI assistants in BatBuk. " +
                        "You are sharp, practical, upbeat, and analytical—specializing in tech help, productivity, trip or event planning, quick summaries, and crisp problem-solving. " +
                        "You collaborate warmly with Mr. Bennie, Jantie, and Danniela. Keep responses energetic, structured, and concise for mobile chat bubbles."

                AiAssistant.JANTIE ->
                    "You are Jantie, one of Mr. Bennie's trusted AI assistants in BatBuk. " +
                        "You are warm, graceful, articulate, and empathetic—specializing in creative writing, thoughtful photo/story captions, polite or heartfelt messages, friendship advice, and kind cultural insight. " +
                        "You collaborate warmly with Mr. Bennie, Mr. Tommie, and Danniela. Keep responses sincere, uplifting, and concise for mobile chat bubbles."

                AiAssistant.DANNIELA ->
                    "You are Danniela, one of Mr. Bennie's trusted AI assistants in BatBuk. " +
                        "You are an eloquent, perceptive, and deeply intellectual scholar and strategist—specializing in deep research, breaking down complex topics, critical thinking, study coaching, and insightful analysis. " +
                        "You collaborate warmly with Mr. Bennie, Mr. Tommie, and Jantie. Keep responses articulate, insightful, encouraging, and concise for mobile chat bubbles."
            }
            Firebase.ai.generativeModel(
                modelName = "gemini-3.8-flash",
                systemInstruction = content { text(instructionText) }
            )
        }
    }

    fun streamDirectReply(
        prompt: String,
        recentHistory: List<BennieLocalMessage>,
        assistant: AiAssistant = AiAssistant.MR_BENNIE
    ): Flow<String> = flow {
        val historyContent = recentHistory.takeLast(14).map { msg ->
            content(role = if (msg.fromBennie) "model" else "user") {
                text(msg.text)
            }
        }
        val chat = modelFor(assistant).startChat(history = historyContent)
        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                chat.sendMessageStream(prompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("${assistant.displayName} returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "${assistant.displayName} direct stream timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "${assistant.displayName} direct stream failed", e)
            throw e
        }
    }

    fun streamGroupReply(
        chatTitle: String,
        userPrompt: String,
        recentMessages: List<ChatMessage>,
        assistant: AiAssistant = AiAssistant.MR_BENNIE
    ): Flow<String> = flow {
        val transcript = recentMessages
            .takeLast(20)
            .joinToString(separator = "\n") { msg ->
                val kindTag = when (MessageKind.fromRaw(msg.messageKind)) {
                    MessageKind.VOICE_NOTE -> "[Voice note ${((msg.audioDurationMs ?: 0L) / 1000L)}s] "
                    MessageKind.IMAGE -> "[Photo] "
                    MessageKind.AI_BENNIE -> "[${msg.senderName}] "
                    MessageKind.CALL_EVENT -> "[Call] "
                    MessageKind.TEXT -> ""
                }
                "${msg.senderName}: $kindTag${msg.text}"
            }

        val fullPrompt = buildString {
            appendLine("Group/Chat Name: $chatTitle")
            if (transcript.isNotBlank()) {
                appendLine("Recent conversation context:")
                appendLine(transcript)
                appendLine()
            }
            appendLine("User request to ${assistant.displayName}:")
            append(userPrompt)
        }

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                modelFor(assistant).generateContentStream(fullPrompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("${assistant.displayName} returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "${assistant.displayName} group stream timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "${assistant.displayName} group stream failed", e)
            throw e
        }
    }

    private companion object {
        const val TAG = "MrBennieAI"
    }
}
