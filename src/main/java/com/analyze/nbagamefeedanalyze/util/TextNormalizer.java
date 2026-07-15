package com.analyze.nbagamefeedanalyze.util;

public final class TextNormalizer {

  private TextNormalizer() {}

  public static String toAsciiPunctuation(String text) {
    if (text == null || text.isEmpty()) {
      return text == null ? "" : text;
    }

    return text.replace('\u2013', '-')
        .replace('\u2014', '-')
        .replace('\u2011', '-')
        .replace('\u2010', '-')
        .replace('\u2212', '-')
        .replace('\u2019', '\'')
        .replace('\u2018', '\'')
        .replace('\u201C', '"')
        .replace('\u201D', '"')
        .replace('\u00A0', ' ');
  }
}
