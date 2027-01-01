package devPilot.backend;

import java.net.URI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

	public static void main(String[] args) {
		configureRenderDatabase();
		SpringApplication.run(BackendApplication.class, args);
	}

	private static void configureRenderDatabase() {
		String databaseUrl = System.getenv("DATABASE_URL");
		if (databaseUrl == null || databaseUrl.isBlank()
				|| System.getenv("SPRING_DATASOURCE_URL") != null) {
			return;
		}

		URI uri = URI.create(databaseUrl);
		if (!"postgresql".equals(uri.getScheme()) && !"postgres".equals(uri.getScheme())) {
			throw new IllegalStateException("DATABASE_URL must be a PostgreSQL connection URL.");
		}
		String userInfo = uri.getUserInfo();
		if (userInfo == null || !userInfo.contains(":")) {
			throw new IllegalStateException("DATABASE_URL must include a database username and password.");
		}

		String[] credentials = userInfo.split(":", 2);
		String path = uri.getRawPath();
		if (path == null || path.length() < 2) {
			throw new IllegalStateException("DATABASE_URL must include a database name.");
		}
		String jdbcUrl = "jdbc:postgresql://" + uri.getHost()
				+ (uri.getPort() > 0 ? ":" + uri.getPort() : "")
				+ path
				+ (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
		System.setProperty("spring.datasource.url", jdbcUrl);
		System.setProperty("spring.datasource.username", credentials[0]);
		System.setProperty("spring.datasource.password", credentials[1]);
	}

}
