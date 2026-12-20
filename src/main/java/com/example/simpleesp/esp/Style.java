package com.example.simpleesp.esp;

/** Cách vẽ một mục tiêu: màu RGB, độ đục phần tô, có outline hay không. */
public record Style(int rgb, float fillAlpha, boolean outline) {}
