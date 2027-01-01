package arena;

import com.rabbitmq.client.ConnectionFactory;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Onde está o servidor de mensagens e com que senha se entra. A senha mora num arquivo que não vai para o Git. */
public final class Servidor {
    private Servidor() {}

    /** O deste computador, ligado pelo rabbit/compose.yaml. O Compose lê a senha no mesmo arquivo. */
    public static ConnectionFactory daqui() { return com(Path.of("rabbit", ".env")); }

    static ConnectionFactory com(Path env) {
        Properties linhas = new Properties();
        try (Reader texto = Files.newBufferedReader(env)) {
            linhas.load(texto);
        } catch (IOException e) {
            throw new IllegalStateException("não achei " + env + ": crie o arquivo, com a linha RABBIT_SENHA=...", e);
        }
        String senha = linhas.getProperty("RABBIT_SENHA", "");
        if (senha.isBlank()) throw new IllegalStateException("falta a linha RABBIT_SENHA=... em " + env);
        ConnectionFactory servidor = new ConnectionFactory();
        servidor.setHost("127.0.0.1");
        servidor.setUsername("clube");
        servidor.setPassword(senha);
        servidor.setAutomaticRecoveryEnabled(false);      // quem liga de novo é a FilaNoRabbit, na pergunta seguinte
        return servidor;
    }
}
