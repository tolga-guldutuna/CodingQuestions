import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Objects;
import java.util.Stack;

/**
 * Dependency-free checks for a selection of the exercises. Exits with status 1 when a check fails.
 * Reflection is used because most exercises keep their solution in a private static method.
 */
public class AlgorithmTests {
  private static int passed = 0;
  private static int failed = 0;

  public static void main(String[] args) throws Exception {
    check("one edit: extra character inside", true, call(OneEdit.class, "isOneEditAway", "abcd", "abxcd"));
    check("one edit: extra character at the end", true, call(OneEdit.class, "isOneEditAway", "abc", "abcd"));
    check("one edit: empty and one character", true, call(OneEdit.class, "isOneEditAway", "", "a"));
    check("one edit: two replacements", false, call(OneEdit.class, "isOneEditAway", "abcd", "axyd"));

    check("rotation", true, call(StringRotation.class, "isRotation", "waterbottle", "erbottlewat"));
    check("not a rotation", false, call(StringRotation.class, "isRotation", "abc", "acb"));

    for (String method : new String[] {"doBasicCompression", "doBasicCompression2"}) {
      check(method, "a2b1c5a3", call(BasicStringCompression.class, method, "aabcccccaaa"));
      check(method + ": not shorter", "abc", call(BasicStringCompression.class, method, "abc"));
      check(method + ": empty", "", call(BasicStringCompression.class, method, ""));
    }

    for (String method : new String[] {"zeroMatrix", "zeroMatrix2"}) {
      int[][] matrix = {{1, 2, 0}, {4, 5, 6}, {7, 8, 9}};
      call(ZeroMatrix.class, method, (Object) matrix);
      check(method, "[[0, 0, 0], [4, 5, 0], [7, 8, 0]]", Arrays.deepToString(matrix));
    }

    int[][] square = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
    call(RotateMatrix.class, "rotateMatrix", (Object) square);
    check("rotate matrix", "[[7, 4, 1], [8, 5, 2], [9, 6, 3]]", Arrays.deepToString(square));

    check("reverse int", -321, new ReverseInt().reverse(-123));
    check("reverse int overflow", 0, new ReverseInt().reverse(1534236469));

    check("two sum", "[0, 2]", Arrays.toString(new TwoSumTarget().twoSum(new int[] {3, 9, 4}, 7)));
    check("two sum: no pair", "[-1, -1]", Arrays.toString(new TwoSumTarget().twoSum(new int[] {1, 2}, 9)));

    LongestUniqueSubstring substring = new LongestUniqueSubstring();
    for (String text : new String[] {"abcabcbb:3", "bbbb:1", "pwwkew:3", ":0"}) {
      String input = text.split(":")[0];
      int expected = Integer.parseInt(text.split(":")[1]);
      check("unique substring 1 " + text, expected, substring.lengthOfLongestSubstring1(input));
      check("unique substring 2 " + text, expected, substring.lengthOfLongestSubstring2(input));
      check("unique substring 3 " + text, expected, substring.lengthOfLongestSubstring3(input));
    }

    Stack<Integer> stack = new Stack<>();
    stack.addAll(Arrays.asList(3, 1, 2));
    call(SortStack.class, "sortStack", stack);
    check("sort stack: smallest on top", "[3, 2, 1]", stack.toString());

    QueueBackedByStacks.MyQueue queue = new QueueBackedByStacks.MyQueue();
    queue.add(1);
    queue.add(2);
    check("queue keeps insertion order", 1, queue.remove());
    queue.add(3);
    check("queue order after more inserts", 2, queue.remove());
    check("queue length", 1, queue.len());

    MinHeapImpl2Test.MinHeapImpl2 heap = new MinHeapImpl2Test.MinHeapImpl2();
    for (int value : new int[] {5, 3, 8, 1, 9, 2, 2}) heap.insert(value);
    StringBuilder order = new StringBuilder();
    while (!heap.isEmpty()) order.append(heap.removeMin());
    check("min heap order", "1223589", order.toString());

    ValidateBST.BiNode root = new ValidateBST.BiNode(5);
    root.left = new ValidateBST.BiNode(3);
    root.right = new ValidateBST.BiNode(8);
    check("valid BST", true, call(ValidateBST.class, "isValidBST", root));
    root.right.left = new ValidateBST.BiNode(4);
    check("BST violated by a grandchild", false, call(ValidateBST.class, "isValidBST", root));

    System.out.println(passed + " passed, " + failed + " failed");
    if (failed > 0) System.exit(1);
  }

  private static void check(String name, Object expected, Object actual) {
    if (Objects.equals(expected, actual)) {
      passed++;
    } else {
      failed++;
      System.out.println("FAIL " + name + ": expected " + expected + " but was " + actual);
    }
  }

  private static Object call(Class<?> type, String name, Object... args) throws Exception {
    for (Method method : type.getDeclaredMethods()) {
      if (method.getName().equals(name) && method.getParameterCount() == args.length) {
        method.setAccessible(true);
        try {
          return method.invoke(null, args);
        } catch (InvocationTargetException e) {
          return e.getCause().toString();
        }
      }
    }
    throw new NoSuchMethodException(type.getName() + "." + name);
  }
}
