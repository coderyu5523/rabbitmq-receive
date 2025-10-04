package com.example.receive;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.TRUNCATE_EXISTING;
import java.util.Base64;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class FileListener {

    private final ObjectMapper om = new ObjectMapper();
    private final FileProps props;

    public FileListener(FileProps props) {
        this.props = props;
    }

    @RabbitListener(queues = "${app.rabbit.queue}")
    public void onMessage(String body) throws Exception {
        JsonNode j = om.readTree(body);
        String pathRel = j.path("path").asText("a.txt");
        boolean deleted = j.path("deleted").asBoolean(false);
        String b64 = j.path("contentBase64").asText("");

        Path target = Paths.get(props.getTargetPath());
        if (target.getParent() != null) {
            Files.createDirectories(target.getParent());
        }

        if (deleted) {
            if (Files.exists(target)) Files.delete(target);
            System.out.println("[file-sync] deleted: " + target + " (path=" + pathRel + ")");
            return;
        }

        byte[] content = Base64.getDecoder().decode(b64);

        Path tmp = target.resolveSibling(target.getFileName() + ".tmp");
        Files.write(tmp, content, CREATE, TRUNCATE_EXISTING);
        Files.move(tmp, target, REPLACE_EXISTING, ATOMIC_MOVE);

        System.out.println("[file-sync] updated: " + target + " (" + content.length + " bytes, path=" + pathRel + ")");
    }
}
