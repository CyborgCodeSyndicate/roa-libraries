package io.cyborgcode.roa.ui.authentication;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Represents a unique key for identifying user login sessions.
 *
 * <p>This class is used to store authentication details, including the username, password,
 * and the specific {@link BaseLoginClientCore} type associated with a login session.
 * It serves as a key for caching user sessions in {@link BaseLoginClientCore} to
 * facilitate session reuse and prevent redundant logins.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@AllArgsConstructor
@Data
public class LoginKey {

   /** Retains the existing unscoped cache key for legacy clients. */
   public LoginKey(String username, String password, Class<? extends BaseLoginClientCore<?, ?, ?, ?>> type) {
      this(username, password, type, null);
   }

   /**
    * The username associated with the login session.
    */
   private String username;

   /**
    * The password associated with the login session.
    */
   private String password;

   /**
    * The type of {@link BaseLoginClientCore} used for this login session.
    */
   private Class<? extends BaseLoginClientCore<?, ?, ?, ?>> type;

   /** Optional adapter-specific application/environment identity. */
   private String scope;

}
