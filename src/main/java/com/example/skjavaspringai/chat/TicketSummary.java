package com.example.skjavaspringai.chat;

import java.util.List;

/**
 * Structured output: the model fills this record from a support message.
 *
 * @param title one line
 * @param priority LOW, MEDIUM or HIGH
 * @param actions next steps
 */
public record TicketSummary(String title, String priority, List<String> actions) {}
