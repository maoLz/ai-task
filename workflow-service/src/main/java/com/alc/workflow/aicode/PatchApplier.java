package com.alc.workflow.aicode;

import com.alc.workflow.ai.dto.EditDTO;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PatchApplier {

    public static String applyEdits(String source, List<EditDTO> edits) {
        String result = source;
        for (EditDTO edit : edits) {
            result = applySingleEdit(result, edit);
        }
        return result;
    }

    private static String applySingleEdit(String source, EditDTO edit) {
        Pattern pattern = buildTripleAnchorPattern(
                edit.getBefore(),
                edit.getAnchor(),
                edit.getAfter()
        );

        Matcher matcher = pattern.matcher(source);

        if (!matcher.find()) {
            throw new IllegalStateException("Patch anchor not found"+edit.getAnchor());
        }

        int start = matcher.start("anchor");
        int end = matcher.end("anchor");

        if (matcher.find()) {
            throw new IllegalStateException("Patch anchor not unique");
        }

        switch (edit.getType()) {
            case "replace":
                return source.substring(0, start)
                        + edit.getContent()
                        + source.substring(end);

            case "insert_before":
                return source.substring(0, start)
                        + edit.getContent()
                        + source.substring(start);

            case "insert_after":
                return source.substring(0, end)
                        + edit.getContent()
                        + source.substring(end);

            case "delete":
                return source.substring(0, start)
                        + source.substring(end);

            default:
                throw new IllegalArgumentException("Unknown edit type: " + edit.getType());
        }
    }

    /**
     * 构造 before + anchor + after 的宽松匹配正则
     * 所有空白均视为 \\s+
     */
    private static Pattern buildTripleAnchorPattern(
            String before,
            String anchor,
            String after
    ) {
        StringBuilder regex = new StringBuilder();
        regex.append("(?s)");

        if (before != null && !before.isEmpty()) {
            regex.append(toLooseRegex(before));
            regex.append("\\s*");
        }

        regex.append("(?<anchor>");
        regex.append(toLooseRegex(anchor));
        regex.append(")");

        if (after != null && !after.isEmpty()) {
            regex.append("\\s*");
            regex.append(toLooseRegex(after));
        }

        return Pattern.compile(regex.toString());
    }

    /**
     * 将任意文本转成“忽略空白”的安全正则
     */
    private static String toLooseRegex(String text) {
        StringBuilder sb = new StringBuilder();
        boolean inWhitespace = false;

        for (char c : text.toCharArray()) {
            if (Character.isWhitespace(c)) {
                if (!inWhitespace) {
                    sb.append("\\s+");
                    inWhitespace = true;
                }
            } else {
                inWhitespace = false;
                sb.append(Pattern.quote(String.valueOf(c)));
            }
        }
        return sb.toString();
    }
}
