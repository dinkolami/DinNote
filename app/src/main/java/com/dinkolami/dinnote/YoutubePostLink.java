package com.dinkolami.dinnote;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Recognises standalone YouTube video links without accepting arbitrary embed HTML. */
final class YoutubePostLink {
    private static final Pattern LINE = Pattern.compile("(?m)^[ \\t]*(https?://[^\\s]+)[ \\t]*(?:\\r?\\n|$)", Pattern.CASE_INSENSITIVE);
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    static final class Match {
        final int start, end;
        final String id;
        Match(int start, int end, String id) { this.start = start; this.end = end; this.id = id; }
    }
    static String videoId(String url) {
        try {
            URI uri = new URI(url);
            if (!"https".equalsIgnoreCase(uri.getScheme()) && !"http".equalsIgnoreCase(uri.getScheme())) return null;
            if (uri.getHost() == null || uri.getRawUserInfo() != null || uri.getPort() != -1) return null;
            String host = uri.getHost().toLowerCase(java.util.Locale.ROOT);
            String path = uri.getRawPath();
            String id = null;
            if ("youtu.be".equals(host)) {
                if (path != null && path.startsWith("/")) id = path.substring(1);
            } else if ("youtube.com".equals(host) || "www.youtube.com".equals(host) || "m.youtube.com".equals(host)) {
                if ("/watch".equals(path)) {
                    String query = uri.getRawQuery();
                    if (query == null) return null;
                    for (String field : query.split("&")) {
                        if (field.startsWith("v=")) {
                            if (id != null) return null;
                            id = field.substring(2);
                        }
                    }
                } else if (path != null && (path.startsWith("/shorts/") || path.startsWith("/embed/") || path.startsWith("/live/"))) {
                    id = path.substring(path.lastIndexOf('/') + 1);
                    if (path.substring(1).indexOf('/') != path.lastIndexOf('/') - 1) return null;
                }
            }
            return id != null && ID.matcher(id).matches() ? id : null;
        } catch (java.net.URISyntaxException | IllegalArgumentException e) {
            return null;
        }
    }
    static List<Match> find(String text) {
        List<Match> result = new ArrayList<>();
        if (text == null) return result;
        Matcher matcher = LINE.matcher(text);
        while (matcher.find()) {
            String id = videoId(matcher.group(1));
            if (id != null) result.add(new Match(matcher.start(), matcher.end(), id));
        }
        return result;
    }
}
