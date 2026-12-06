package io.codemc.bot;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.slf4j.LoggerFactory;

import io.codemc.api.jenkins.JenkinsAPI;
import io.codemc.api.reposilite.ReposiliteAPI;
import io.codemc.bot.config.ConfigHandler;
import io.codemc.bot.utils.APIUtil;

public class MockCodeMCBot extends CodeMCBot {

    public static final MockCodeMCBot INSTANCE = new MockCodeMCBot();

    private MockCodeMCBot() {
        logger = LoggerFactory.getLogger(MockCodeMCBot.class);
        configHandler = new ConfigHandler();
        configHandler.loadConfig();

        setTestConfig();
        start();
    }

    public void setTestConfig() {
        // Set the Reposilite manager token secret (see the API's .github/test.sh)
        try {
            File file = new File("/tmp/reposilite.secret");
            if (file.exists()) {
                String secret = Files.readString(file.toPath()).trim();
                configHandler.set(secret, "reposilite", "secret");
            } else {
                logger.warn("Failed to read the Reposilite secret from file: File does not exist");
            }
        } catch (IOException e) {
            logger.error("Failed to read the Reposilite secret from file", e);
        }

        // Set GitHub Token
        String token = System.getenv("GITHUB_TOKEN");
        if (token != null && !token.isEmpty()) {
            configHandler.set(System.getenv("GITHUB_TOKEN"), "github");
        }
    }

    @Override
    void start() {
        logger.info("Starting test bot...");

        validateConfig();
        initializeAPI();
    }

    public void create(String username, String job) {
        String link = "https://github.com/" + username + "/" + job;
        if (!JenkinsAPI.existsUser(username)) {
            String password = APIUtil.newPassword();
            APIUtil.createJenkinsJob(null, username, password, job, link, false);
            APIUtil.createRepository(null, username, password);
        } else {
            JenkinsAPI.createJenkinsJob(username, job, link, JenkinsAPI.isFreestyle(link));
        }
    }

    public void delete(String username) {
        JenkinsAPI.deleteUser(username);
        ReposiliteAPI.deleteReposilite(username);
    }
}
