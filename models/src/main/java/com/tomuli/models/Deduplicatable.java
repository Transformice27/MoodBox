package com.tomuli.models;

/**
 * 可去重的
 */
public interface Deduplicatable {
    Object getDuplicateKey();
}
