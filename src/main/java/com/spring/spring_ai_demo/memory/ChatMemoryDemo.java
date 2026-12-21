package com.spring.spring_ai_demo.memory;

import java.util.List;

import com.spring.spring_ai_demo.dto.MessageDto;
import com.spring.spring_ai_demo.dto.SessionDetails;
import com.spring.spring_ai_demo.dto.SessionDto;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/memory")
public class ChatMemoryDemo {

    private static final String OWNER_METADATA_KEY = "ownerId";

    private final ChatClient chatClient;
    private final SessionService sessionService;

    public ChatMemoryDemo(ChatClient chatClient, SessionService sessionService) {
        this.chatClient = chatClient;
        this.sessionService = sessionService;
    }

    @PostMapping("/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionDto createSession(@RequestParam String ownerId) {
        Session session = sessionService.create(CreateSessionRequest.builder()
                .metadata(OWNER_METADATA_KEY, ownerId)
                .build());
        return SessionDto.from(session);
    }

    @PostMapping("/sessions/{sessionId}/messages")
    public String sessionChat(@PathVariable String sessionId,
                              @RequestParam String ownerId,
                              @RequestParam String question) {
        Session session = sessionService.findOrCreate(CreateSessionRequest.builder()
                .id(sessionId)
                .metadata(OWNER_METADATA_KEY, ownerId)
                .build());

        if (!ownerId.equals(session.metadata().get(OWNER_METADATA_KEY))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found");
        }

        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }

    @GetMapping("/sessions")
    public List<SessionDto> listSessions(@RequestParam String ownerId) {
        return sessionService.findByMetadata(OWNER_METADATA_KEY, ownerId)
                .stream().map(SessionDto::from)
                .toList();
    }

    @GetMapping("/sessions/{sessionId}")
    public SessionDetails readSession(@PathVariable String sessionId,
                                      @RequestParam String ownerId) {
        Session session = findOwnedSession(sessionId, ownerId);
        List<MessageDto> messages = sessionService.getActiveMessages(sessionId).stream()
                .map(msg -> new MessageDto(msg.getMessageType().name(), msg.getText()))
                .toList();
        return new SessionDetails(SessionDto.from(session), messages);
    }

    @DeleteMapping("/sessions/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSession(@PathVariable String sessionId,
                              @RequestParam String ownerId) {
        findOwnedSession(sessionId, ownerId);
        sessionService.delete(sessionId);
    }

    private Session findOwnedSession(String sessionId, String ownerId) {
        Session session = sessionService.findById(sessionId);
        if (session == null || !ownerId.equals(session.metadata().get(OWNER_METADATA_KEY))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found");
        }
        return session;
    }
}
