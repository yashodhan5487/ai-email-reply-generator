//package com.email.email.Writer.Services;
//
//import com.email.email.Writer.Dto.EmailRequest;
//import lombok.AllArgsConstructor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.HttpHeaders;
//import org.springframework.stereotype.Service;
//import org.springframework.web.reactive.function.client.WebClient;
//import tools.jackson.databind.JsonNode;
//import tools.jackson.databind.ObjectMapper;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Service
//@AllArgsConstructor
//public class emailGeneratorService {
//
//    private final WebClient webClient;
//
//    @Autowired
//    public emailGeneratorService(WebClient webClient){
//        this.webClient = webClient;
//    }
//
//    @Value("${gemini.api.url}")
//    private String geminiApiUrl;
//    @Value("${gemini.api.key}")
//    private String geminiApiKey;
//
////    public emailGeneratorService(WebClient webClient) {
////        this.webClient = webClient;
////    }
//
//    public String generateReply(EmailRequest emailRequest){
//        // building prompt
//        String prompt = buildPrompt(emailRequest);
//
//        // craft a request
//        Map<String,Object> map = Map.of(
//                "contents", new Object[]{
//                        Map.of("parts",new Object[]{
//                                Map.of("text",prompt)
//                        })
//        }
//        );
//
//        // Do request and get response
//        String response = webClient.post()
//                .uri(geminiApiUrl + "?key=" + geminiApiKey)
//                .header(HttpHeaders.CONTENT_TYPE, "application/json")
//                .bodyValue(map)
//                .retrieve()
//                .bodyToMono(String.class)
//                .block();
//
//        // return response
//
//        return extractResponseContent(response);
//
//    }
//
//    private String extractResponseContent(String response) {
//        try{
//            ObjectMapper mapper = new ObjectMapper();
//            JsonNode node = mapper.readTree(response);
//
//            return node.path("candidates")
//                    .get(0)
//                    .path("content")
//                    .path("parts")
//                    .get(0)
//                    .path("text")
//                    .asText();
//
//
//        }catch (Exception e){
//            return "Error: "+e.getMessage();
//        }
//    }
//
//    private String buildPrompt(EmailRequest emailRequest) {
//        StringBuilder prompt = new StringBuilder();
//        prompt.append("Generate a professional email reply for the following email content ");
//        if(emailRequest.getTone() != null && emailRequest.getTone().isEmpty()){
//            prompt.append("use this").append(emailRequest.getTone()).append(" tone");
//        }
//        prompt.append("\nOriginal email: \n").append(emailRequest.getEmailContent());
//        return prompt.toString();
//    }
//}

package com.email.email.Writer.Services;

import com.email.email.Writer.Dto.EmailRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmailGeneratorService {

    private final WebClient webClient;

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    public String generateReply(EmailRequest emailRequest) {

        String prompt = buildPrompt(emailRequest);

        Map<String, Object> request = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", prompt)
                        })
                }
        );

//        String response = webClient.post()
//                .uri(geminiApiUrl + "?key=" + geminiApiKey)
//                .header(HttpHeaders.CONTENT_TYPE, "application/json")
//                .bodyValue(request)
//                .retrieve()
//                .bodyToMono(String.class)
//                .block();

        String response = webClient.post()
                .uri(geminiApiUrl + "?key=" + geminiApiKey)
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return extractResponseContent(response);
    }

    private String extractResponseContent(String response) {

        try {

            ObjectMapper mapper = new ObjectMapper();
            JsonNode node = mapper.readTree(response);

            return node.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        } catch (Exception e) {
            return "Error extracting response: " + e.getMessage();
        }
    }

    private String buildPrompt(EmailRequest emailRequest) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("Generate a professional email reply for the following email content. Without subject");

        if (emailRequest.getTone() != null && !emailRequest.getTone().isEmpty()) {
            prompt.append(" Use a ").append(emailRequest.getTone()).append(" tone.");
        }

        prompt.append("\n\nOriginal Email:\n")
                .append(emailRequest.getEmailContent());

        return prompt.toString();
    }
}
