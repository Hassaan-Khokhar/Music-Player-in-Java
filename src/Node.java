public class Node {
    String songPath;  // Full file path of the song
    Node next;
    Node prev;

    public Node(String songPath) {
        this.songPath = songPath;
        this.next = null;
        this.prev = null;
    }
}
