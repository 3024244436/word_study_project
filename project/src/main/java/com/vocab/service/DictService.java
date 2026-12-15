package com.vocab.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vocab.entity.DictEntry;
import com.vocab.mapper.DictMapper;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class DictService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final DictMapper dictMapper;

    public DictService(DictMapper dictMapper) {
        this.dictMapper = dictMapper;
    }

    public DictEntry lookup(String term) {
        if (term == null || term.trim().isEmpty()) {
            return null;
        }
        return dictMapper.selectOne(new LambdaQueryWrapper<DictEntry>()
                .eq(DictEntry::getWord, term.trim())
                .last("LIMIT 1"));
    }

    public String fetchExample(String term) {
        if (term == null || term.trim().isEmpty()) {
            return null;
        }
        HttpURLConnection conn = null;
        try {
            String url = "https://dict.youdao.com/jsonapi?q=" + URLEncoder.encode(term.trim(), "UTF-8");
            conn = (HttpURLConnection) URI.create(url).toURL().openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (conn.getResponseCode() != 200) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            JsonNode pairs = MAPPER.readTree(sb.toString())
                    .path("blng_sents_part")
                    .path("sentence-pair");
            if (pairs.isArray()) {
                for (JsonNode pair : pairs) {
                    String en = stripTags(pair.path("sentence").asText(""));
                    if (en.isEmpty()) {
                        en = stripTags(pair.path("sentence-eng").asText(""));
                    }
                    String zh = stripTags(pair.path("sentence-translation").asText(""));
                    if (!en.isEmpty()) {
                        String combined = zh.isEmpty() ? en : en + "\n" + zh;
                        return combined.length() > 480 ? combined.substring(0, 480) : combined;
                    }
                }
            }
        } catch (Exception ignored) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        return null;
    }

    private String stripTags(String raw) {
        return raw == null ? "" : raw.replaceAll("<[^>]+>", "").trim();
    }
}
