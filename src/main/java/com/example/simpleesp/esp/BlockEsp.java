package com.example.simpleesp.esp;

/** Module ESP dựa trên loại block. */
public interface BlockEsp {
	boolean isEnabled();

	/** @return Style nếu block này thuộc module, ngược lại null. */
	Style match(String blockId);
}
