package com.example.partd;
import java.util.StringJoiner;
public class MutableVsImmutable21 {
    public static void main(String[] args) {
        // === Bad in loops: '+' repeatedly creates new String objects ===
        String s = "";
        for (int i = 0; i < 5; i++) {
            s = s + i; // new object every time
        }
        System.out.println("Concatenation with '+': " + s);
        // === Good: StringBuilder mutates in place ===
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            sb.append(i);
        }
        System.out.println("StringBuilder: " + sb);
        // === Thread-safe alternative: StringBuffer (use ONLY if needed) ===
        StringBuffer sbuf = new StringBuffer();
        for (int i = 0; i < 5; i++) {
            sbuf.append(i);
        }
        System.out.println("StringBuffer: " + sbuf);
        // === Joining with delimiter ===
        String joined = String.join(",", "Asha", "Bala", "Charan");
        System.out.println("String.join: " + joined);
        // === StringJoiner for streaming scenarios ===
        StringJoiner joiner = new StringJoiner(" | ", "[", "]");
        joiner.add("HEALTHCARE").add("RETAIL").add("FINANCE");
        System.out.println("StringJoiner: " + joiner);
        // === repeat & indent (Java 11/12+) ===
        System.out.println("=".repeat(20));
        System.out.println("Title\nSub".indent(2));
    }
}
