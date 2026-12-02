package com.glms.util.auth;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.Console;
import java.util.Arrays;
import java.util.Scanner;

/**
 * Run as a Java Application to generate a BCrypt hash for the initial
 * GLMS_USER provisioning SQL. Prefer a terminal so password input is hidden.
 */
public final class PasswordHashGenerator {
    private PasswordHashGenerator() {}

    public static void main(String[] args) {
        Console console = System.console();
        char[] password;
        if (console != null) {
            password = console.readPassword("Enter password to hash: ");
        } else {
            System.out.print("Enter password to hash (input may be visible in IDE console): ");
            password = new Scanner(System.in).nextLine().toCharArray();
        }

        if (password == null || password.length < 12) {
            System.err.println("Use a password of at least 12 characters.");
            return;
        }

        try {
            System.out.println(new BCryptPasswordEncoder(12).encode(new String(password)));
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
