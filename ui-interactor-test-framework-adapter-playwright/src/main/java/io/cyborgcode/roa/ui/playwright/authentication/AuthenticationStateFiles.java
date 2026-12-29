package io.cyborgcode.roa.ui.playwright.authentication;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.options.Cookie;
import com.microsoft.playwright.options.SameSiteAttribute;
import io.cyborgcode.roa.ui.authentication.LoginKey;
import io.cyborgcode.roa.ui.authentication.SessionInfo;
import io.cyborgcode.roa.ui.exceptions.AuthenticationUiException;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

/** File persistence for the existing authentication cache; never owns browser resources. */
final class AuthenticationStateFiles {
   private static final Gson JSON = new Gson();
   private static final Map<Path, DirectoryLock> DIRECTORY_LOCKS = new HashMap<>();

   private AuthenticationStateFiles() { }

   static String digest(String value) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
               .digest(value.getBytes(StandardCharsets.UTF_8)));
      } catch (NoSuchAlgorithmException e) {
         throw new IllegalStateException("SHA-256 is required by the Java runtime", e);
      }
   }

   static String identity(LoginKey key) {
      // Serialize separate values to avoid delimiter collisions. Neither the
      // credentials nor their individual hashes are written into file names.
      return digest(JSON.toJson(Arrays.asList(key.getType().getName(), key.getUsername(),
            key.getPassword(), key.getScope() == null ? "" : key.getScope())));
   }

   static SessionInfo<List<Cookie>> read(Path directory, LoginKey key) {
      String id = identity(key);
      Path file = directory.resolve(id + ".json");
      String content;
      if (!Files.exists(directory)) {
         return null;
      }
      try (DirectoryLock local = lockDirectory(directory);
           FileChannel channel = FileChannel.open(local.directory.resolve(".roa-auth.lock"),
                 StandardOpenOption.CREATE, StandardOpenOption.WRITE);
           FileLock lock = channel.lock()) {
         content = Files.readString(file);
      } catch (NoSuchFileException e) {
         return null;
      } catch (IOException e) {
         throw new AuthenticationUiException("Cannot read authentication state file: " + file, e);
      }
      return parse(file, id, content);
   }

   private static SessionInfo<List<Cookie>> parse(Path file, String id, String content) {
      try {
         JsonObject envelope = JsonParser.parseString(content).getAsJsonObject();
         if (envelope.get("version").getAsInt() != 1 || !id.equals(envelope.get("identity").getAsString())) {
            throw new IllegalArgumentException();
         }
         UUID revision = envelope.has("revision")
               ? UUID.fromString(envelope.getAsJsonPrimitive("revision").getAsString()) : null;
         String url = envelope.get("urlAfterLogin").getAsString();
         URI destination = URI.create(url);
         if (destination.getHost() == null || !("http".equals(destination.getScheme())
               || "https".equals(destination.getScheme()))) {
            throw new IllegalArgumentException();
         }
         JsonObject state = envelope.getAsJsonObject("storageState");
         if (!state.get("cookies").isJsonArray() || !state.get("origins").isJsonArray()) {
            throw new IllegalArgumentException();
         }
         Cookie[] cookies = JSON.fromJson(state.get("cookies"), Cookie[].class);
         for (int i = 0; i < cookies.length; i++) {
            JsonObject cookie = state.getAsJsonArray("cookies").get(i).getAsJsonObject();
            if (cookie.has("sameSite") && !cookie.get("sameSite").isJsonNull()) {
               cookies[i].sameSite = SameSiteAttribute.valueOf(cookie.get("sameSite").getAsString()
                     .toUpperCase(java.util.Locale.ROOT));
            }
         }
         JsonObject localStorage = new JsonObject();
         String origin = destination.getScheme() + "://" + destination.getRawAuthority();
         for (var element : state.getAsJsonArray("origins")) {
            JsonObject entry = element.getAsJsonObject();
            if (origin.equals(entry.get("origin").getAsString())) {
               for (var item : entry.getAsJsonArray("localStorage")) {
                  JsonObject pair = item.getAsJsonObject();
                  localStorage.addProperty(pair.get("name").getAsString(), pair.get("value").getAsString());
               }
            }
         }
         SessionInfo<List<Cookie>> session = new SessionInfo<>(List.of(cookies), localStorage.toString(), state.toString(), url);
         return revision == null ? session : new FileSession(session, revision);
      } catch (RuntimeException e) {
         // Parser exceptions can contain source values. Keep saved authentication
         // data out of exception text and reports.
         throw new AuthenticationUiException("Invalid authentication state file: " + file, null);
      }
   }

   static SessionInfo<List<Cookie>> prepareWrite(SessionInfo<List<Cookie>> session) {
      return new FileSession(session, null);
   }

   static void write(Path directory, LoginKey key, SessionInfo<List<Cookie>> session) {
      String id = identity(key);
      UUID revision = UUID.randomUUID();
      Path temporary = null;
      try {
         Files.createDirectories(directory);
         try (DirectoryLock local = lockDirectory(directory);
              FileChannel channel = FileChannel.open(local.directory.resolve(".roa-auth.lock"),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
              FileLock lock = channel.lock()) {
            temporary = Files.createTempFile(directory, ".roa-auth-", ".tmp");
            JsonObject envelope = new JsonObject();
            envelope.addProperty("version", 1);
            envelope.addProperty("identity", id);
            envelope.addProperty("revision", revision.toString());
            envelope.addProperty("urlAfterLogin", session.getUrlAfterLogin());
            envelope.add("storageState", JsonParser.parseString(session.getStorageState()));
            Files.writeString(temporary, envelope.toString());
            Files.move(temporary, directory.resolve(id + ".json"),
                  StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         }
         // Only a newly prepared session can receive a revision. Previously read sessions keep theirs.
         if (session instanceof FileSession fileSession && fileSession.revision == null) {
            fileSession.revision = revision;
         }
      } catch (IOException | RuntimeException failure) {
         if (temporary != null) {
            try {
               Files.deleteIfExists(temporary);
            } catch (IOException cleanupFailure) {
               failure.addSuppressed(cleanupFailure);
            }
         }
         throw new AuthenticationUiException("Cannot save authentication state in: " + directory, failure);
      }
   }

   static void delete(Path directory, LoginKey key) {
      deleteOrReadReplacement(directory, key, null);
   }

   /** Compares and deletes under the same file lock. An explicit delete supplies no rejected snapshot. */
   static SessionInfo<List<Cookie>> deleteOrReadReplacement(Path directory, LoginKey key,
                                                            SessionInfo<List<Cookie>> rejected) {
      if (!Files.exists(directory)) {
         return null;
      }
      String id = identity(key);
      Path file = directory.resolve(id + ".json");
      try (DirectoryLock local = lockDirectory(directory);
           FileChannel channel = FileChannel.open(local.directory.resolve(".roa-auth.lock"),
                 StandardOpenOption.CREATE, StandardOpenOption.WRITE);
           FileLock lock = channel.lock()) {
         if (rejected != null) {
            SessionInfo<List<Cookie>> current = parse(file, id, Files.readString(file));
            if (!sameSnapshot(current, rejected)) {
               return current;
            }
         }
         Files.deleteIfExists(file);
         return null;
      } catch (NoSuchFileException e) {
         return null;
      } catch (IOException e) {
         throw new AuthenticationUiException("Cannot invalidate authentication state in: " + directory, e);
      }
   }

   private static boolean sameSnapshot(SessionInfo<List<Cookie>> current, SessionInfo<List<Cookie>> rejected) {
      UUID currentRevision = current instanceof FileSession fileSession ? fileSession.revision : null;
      UUID rejectedRevision = rejected instanceof FileSession fileSession ? fileSession.revision : null;
      if (currentRevision != null || rejectedRevision != null) {
         return Objects.equals(currentRevision, rejectedRevision);
      }
      return Objects.equals(current.getUrlAfterLogin(), rejected.getUrlAfterLogin())
            && rejected.getStorageState() != null
            && JsonParser.parseString(current.getStorageState()).equals(JsonParser.parseString(rejected.getStorageState()));
   }

   private static final class FileSession extends SessionInfo<List<Cookie>> {
      private UUID revision;

      private FileSession(SessionInfo<List<Cookie>> session, UUID revision) {
         super(session.getCookies(), session.getLocalStorage(), session.getStorageState(), session.getUrlAfterLogin());
         this.revision = revision;
      }
   }

   private static DirectoryLock lockDirectory(Path directory) throws IOException {
      Path canonical = directory.toRealPath();
      DirectoryLock local;
      synchronized (DIRECTORY_LOCKS) {
         local = DIRECTORY_LOCKS.computeIfAbsent(canonical, DirectoryLock::new);
         local.users++;
      }
      // Never hold the registry monitor while waiting for a directory or OS lock.
      local.lock.lock();
      return local;
   }

   /** Counts holders and waiters so completed directories do not accumulate in memory. */
   private static final class DirectoryLock implements AutoCloseable {
      private final Path directory;
      private final ReentrantLock lock = new ReentrantLock();
      private int users;

      private DirectoryLock(Path directory) {
         this.directory = directory;
      }

      @Override
      public void close() {
         lock.unlock();
         synchronized (DIRECTORY_LOCKS) {
            if (--users == 0) {
               DIRECTORY_LOCKS.remove(directory);
            }
         }
      }
   }
}
