package com.example.java26,agent:

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import java.net.URI;
import java.net.http.*;
import java.util.*;

public class AIAgent {
        static final String HOST = "https://openrouter.ai";
        static final String MODEL = "google/gemini-3.8-flash";
        static final ObjectMapper MAPPER = JsonMapper.builder().build();
        static final HttpClient CLIENT = HttpClient.newHttpClient();

        public static void main (String[]args) throws Exception {
            Response r = send(new Request(MODEL, "Svara kort.", "Hej! Vem är du?"));
            IO.println(text(r));
        }

    static Response send(Request req) throws Exception {
        var http = HttpRequest.newBuilder(URI.create(HOST + "/api/v1/responses"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + System.getenv("OPENROUTER_API_KEY"))
                .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(req)))
                .build();
        var res = CLIENT.send(http, HttpResponse.BodyHandlers.ofString());
        return MAPPER.readValue(res.body(), Response.class);
    }

    // svaret är en lista output-items. textsvaret ligger i items av typen "message"
    static String text(Response r) {
        var sb = new StringBuilder();
        for (OutputItem item : r.output())
            if ("message".equals(item.type()) && item.content() != null)
                for (OutputContentPart p : item.content())
                    if ("output_text".equals(p.type())) sb.append(p.text());
        return sb.toString();
    }
}

@JsonInclude(JsonInclude.Include.NON_NULL)       // null-fält skickas inte alls
record Request(String model, String instructions, String input) {}
record Response(String id, List<OutputItem> output) {}
record OutputItem(String type, List<OutputContentPart> content) {}
record OutputContentPart(String type, String text) {}