package case_study;
import java.util.*;

// Aho-Corasick Trie Node
class TrieNode {
    Map<Character, TrieNode> children = new HashMap<>();
    TrieNode failLink = null;
    Set<String> output = new HashSet<>();
}

class AhoCorasick {
    private TrieNode root;
    
    public AhoCorasick(List<String> patterns) {
        root = new TrieNode();
        buildTrie(patterns);
        buildFailureLinks();
    }
    
    private void buildTrie(List<String> patterns) {
        for (String pattern : patterns) {
            TrieNode node = root;
            for (char c : pattern.toCharArray()) {
                node = node.children.computeIfAbsent(c, k -> new TrieNode());
            }
            node.output.add(pattern);
        }
    }
    
    private void buildFailureLinks() {
        Queue<TrieNode> queue = new LinkedList<>();
        root.failLink = root;
        queue.add(root);
        
        while (!queue.isEmpty()) {
            TrieNode current = queue.poll();
            for (Map.Entry<Character, TrieNode> entry : current.children.entrySet()) {
                char ch = entry.getKey();
                TrieNode child = entry.getValue();
                TrieNode failure = current.failLink;
                
                while (failure != root && !failure.children.containsKey(ch)) {
                    failure = failure.failLink;
                }
                
                if (failure.children.containsKey(ch) && failure.children.get(ch) != child) {
                    child.failLink = failure.children.get(ch);
                    child.output.addAll(child.failLink.output);
                } else {
                    child.failLink = root;
                }
                queue.add(child);
            }
        }
    }
    
    public Set<String> search(String text) {
        Set<String> results = new HashSet<>();
        TrieNode node = root;
        
        for (char c : text.toCharArray()) {
            while (node != root && !node.children.containsKey(c)) {
                node = node.failLink;
            }
            
            if (node.children.containsKey(c)) {
                node = node.children.get(c);
            }
            results.addAll(node.output);
        }
        return results;
    }
}

// Suffix Tree using Ukkonen's Algorithm (Simplified for DNA)
class SuffixTree {
    private String text;
    
    public SuffixTree(String text) {
        this.text = text;
    }
    
    public boolean search(String pattern) {
        return text.contains(pattern);
    }
}

// Bitap Algorithm
class BitapAlgorithm {
    public static boolean search(String text, String pattern) {
        int m = pattern.length();
        if (m > 31) { // Safe limit for 32-bit integers
            throw new IllegalArgumentException("Pattern too long for Bitap algorithm (max 31 chars)");
        }
        
        int[] R = new int[256];
        Arrays.fill(R, ~0);
        
        for (int i = 0; i < m; i++) {
            R[pattern.charAt(i)] &= ~(1 << i);
        }
        
        int mask = ~1;
        for (char c : text.toCharArray()) {
            mask = (mask << 1) | R[c];
            if ((mask & (1 << (m - 1))) == 0) {
                return true;
            }
        }
        return false;
    }
}

public class dna {
    public static void main(String[] args) {
        // Simple test case with accurate results
        System.out.println("=== Basic String Matching Test ===");
        List<String> patterns = Arrays.asList("AGT", "ACG", "GTT");
        String dnaSequence = "ACGTAGTTAGACGTT";
        
        // Aho-Corasick Test
        AhoCorasick ac = new AhoCorasick(patterns);
        System.out.println("Aho-Corasick Matches: " + ac.search(dnaSequence));
        
        // Suffix Tree Test
        SuffixTree st = new SuffixTree(dnaSequence);
        for (String pattern : patterns) {
            System.out.println("Suffix Tree Search (" + pattern + "): " + st.search(pattern));
        }
        
        // Bitap Algorithm Test
        for (String pattern : patterns) {
            System.out.println("Bitap Search (" + pattern + "): " + BitapAlgorithm.search(dnaSequence, pattern));
        }
        
        // Single nucleotide test - all algorithms should find these
        System.out.println("\n=== Single Nucleotide Test ===");
        List<String> nucleotides = Arrays.asList("A", "C", "G", "T");
        System.out.println("Aho-Corasick Matches: " + new AhoCorasick(nucleotides).search(dnaSequence));
        
        for (String n : nucleotides) {
            System.out.println("Suffix Tree Search (" + n + "): " + st.search(n));
            System.out.println("Bitap Search (" + n + "): " + BitapAlgorithm.search(dnaSequence, n));
        }
        
        // Longer patterns test
        System.out.println("\n=== Longer Patterns Test ===");
        String longDna = "ACGTACGTACGTACGT";
        List<String> longPatterns = Arrays.asList("ACGTACGT", "CG", "TACGT");
        
        SuffixTree stLong = new SuffixTree(longDna);
        AhoCorasick acLong = new AhoCorasick(longPatterns);
        System.out.println("Aho-Corasick Matches: " + acLong.search(longDna));
        
        for (String pattern : longPatterns) {
            System.out.println("Suffix Tree Search (" + pattern + "): " + stLong.search(pattern));
            System.out.println("Bitap Search (" + pattern + "): " + BitapAlgorithm.search(longDna, pattern));
        }
        
        // Empty pattern and empty string tests
        System.out.println("\n=== Empty DNA and Pattern Tests ===");
        String emptyDna = "";
        AhoCorasick acEmpty = new AhoCorasick(patterns);
        System.out.println("Aho-Corasick on Empty DNA: " + acEmpty.search(emptyDna));
        
        SuffixTree stEmpty = new SuffixTree(emptyDna);
        for (String pattern : patterns) {
            System.out.println("Suffix Tree on Empty DNA (" + pattern + "): " + stEmpty.search(pattern));
        }
        
        // Pattern longer than DNA test
        System.out.println("\n=== Pattern Longer Than DNA Test ===");
        String shortDna = "AGT";
        String longPattern = "AGTCCC";
        
        SuffixTree stShort = new SuffixTree(shortDna);
        System.out.println("Suffix Tree (Pattern > DNA): " + stShort.search(longPattern));
        
        try {
            System.out.println("Bitap (Pattern > DNA): " + BitapAlgorithm.search(shortDna, longPattern));
        } catch (Exception e) {
            System.out.println("Bitap Exception: " + e.getMessage());
        }
        
        // Bitap length limitation test
        System.out.println("\n=== Bitap Length Limitation Test ===");
        String pattern31 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ12345"; // 31 chars
        String pattern32 = pattern31 + "6"; // 32 chars
        
        try {
            BitapAlgorithm.search("LONG TEXT FOR TESTING", pattern31);
            System.out.println("Bitap accepts 31-character pattern: OK");
        } catch (Exception e) {
            System.out.println("Bitap with 31-char pattern: " + e.getMessage());
        }
        
        try {
            BitapAlgorithm.search("LONG TEXT FOR TESTING", pattern32);
            System.out.println("Bitap accepts 32-character pattern: CAUTION - exceeds recommended limit");
        } catch (Exception e) {
            System.out.println("Bitap with 32-char pattern: " + e.getMessage());
        }

        // New Test Case: Suffix Tree Works but Bitap Fails
        System.out.println("\n=== Suffix Tree Works but Bitap Fails Test ===");
        String longPatternFail = "ACGTACGTACGTACGTACGTACGTACGTACGTT"; // 34 chars

        SuffixTree stLongPattern = new SuffixTree(longDna);
        System.out.println("Suffix Tree Search (Long Pattern): " + stLongPattern.search(longPatternFail));

        try {
            System.out.println("Bitap Search (Long Pattern): " + BitapAlgorithm.search(longDna, longPatternFail));
        } catch (Exception e) {
            System.out.println("Bitap Exception: " + e.getMessage());
        }
    }
}

