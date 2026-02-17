package i221334_i221212_C;

import java.util.LinkedHashMap;
import java.util.Map;

public class SymbolTable {
    
    // Using LinkedHashMap to maintain insertion order
    private Map<String, SymbolTableEntry> table;

    public SymbolTable() {
        this.table = new LinkedHashMap<>();
    }

    // Inner class representing a row in the symbol table
    public static class SymbolTableEntry {
        String name;
        String type; // e.g., "IDENTIFIER"
        int firstOccurrence;
        int frequency;

        public SymbolTableEntry(String name, String type, int firstOccurrence) {
            this.name = name;
            this.type = type;
            this.firstOccurrence = firstOccurrence;
            this.frequency = 1;
        }
        
        @Override
        public String toString() {
            return String.format("%-20s | %-15s | Line: %-5d | Freq: %d", 
                    name, type, firstOccurrence, frequency);
        }
    }

    // Method to insert or update an identifier in the table
    public void insert(String name, String type, int line) {
        if (table.containsKey(name)) {
            // If it exists, just increment the frequency
            table.get(name).frequency++;
        } else {
            // If new, add it to the table
            table.put(name, new SymbolTableEntry(name, type, line));
        }
    }

    public void printTable() {
        System.out.println("\n--- Symbol Table ---");
        System.out.println("Name                 | Type            | First Occur | Frequency");
        System.out.println("----------------------------------------------------------------");
        for (SymbolTableEntry entry : table.values()) {
            System.out.println(entry);
        }
    }
}
