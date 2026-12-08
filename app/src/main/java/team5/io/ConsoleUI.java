package team5.io;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import team5.Pair;
import java.util.TimeZone;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.CompletableFuture;



public class ConsoleUI extends UserInterface{
	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
  private ArrayList<Entry> entries = new ArrayList<>();
  private static BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

	public ConsoleUI() {
        DATE_FORMAT.setTimeZone(TimeZone.getDefault());
        DATE_FORMAT.setLenient(false);
    }

    
  
	public void clear() {
    entries.clear();
	}

    @Override
    public void print(String text) {
      entries.add(new Entry(Type.PRINT, text, null, null, null, null, null));
    }

  @Override
  public CompletableFuture<String> getString(String prompt, String autoFillString) {
    CompletableFuture<String> handler = new CompletableFuture<>();
    entries.add(new Entry(Type.STRING, prompt, autoFillString, null, null, null, handler));
    return handler;
  }
  


  @Override
  public CompletableFuture<Integer> getInt(String characterLimitPromptString, int autoFillInt) {
    CompletableFuture<Integer> handler = new CompletableFuture<>();
    entries.add(new Entry(Type.INT, characterLimitPromptString, null, null, Integer.valueOf(autoFillInt), null, handler));
    return handler;
  }

    @Override
    public CompletableFuture<java.util.Date> getDate(String prompt) {
    CompletableFuture<java.util.Date> handler = new CompletableFuture<>();
    entries.add(new Entry(Type.DATE, prompt, null, null, null, DATE_FORMAT, handler));
    return handler;
    }

    @Override
    public CompletableFuture<java.util.List<String>> getStringList(String prompt) {
      		return getStringList(prompt, new ArrayList<String>());
    }

    @Override
    public CompletableFuture<java.util.List<String>> getStringList(String prompt, List<String> autoFillList) {
      CompletableFuture<java.util.List<String>> handler = new CompletableFuture<>();
      entries.add(new Entry(Type.STRING_LIST, prompt, null, autoFillList, null, null, handler));
      return handler;
    }

    @Override
    public CompletableFuture<java.util.List<team5.Pair<Character, Character>>> getMatch(String prompt, List<String> firstCol, List<String> secondCol) {
      CompletableFuture<java.util.List<team5.Pair<Character, Character>>> handler = new CompletableFuture<>();
      entries.add(new Entry(Type.MATCH, prompt, null, null, new PairList(firstCol, secondCol), null, handler));
      return handler;
    }

    @Override
    public CompletableFuture<Integer> getOneChoice(String questionTypePrompt, List<String> questionTypeList) {
      CompletableFuture<Integer> handler = new CompletableFuture<>();
      entries.add(new Entry(Type.RADIO, questionTypePrompt, null, questionTypeList, null, null, handler));
      return handler;
    }

    @Override
    public CompletableFuture<java.util.List<Integer>> getMultipleChoice(String prompt, List<String> options) {
      CompletableFuture<java.util.List<Integer>> handler = new CompletableFuture<>();
      entries.add(new Entry(Type.CHECKBOX, prompt, null, options, null, null, handler));
      return handler;
    }

    @Override
    public CompletableFuture<Boolean> getTrueFalse(String prompt) {
      CompletableFuture<Boolean> handler = new CompletableFuture<>();
      entries.add(new Entry(Type.TRUE_FALSE, prompt, null, null, null, null, handler));
      return handler;
    }

    @Override
    public CompletableFuture<Integer> getBoundedInt(String prompt, int scaleLowerBound, int scaleUpperBound) {
      CompletableFuture<Integer> handler = new CompletableFuture<>();
      entries.add(new Entry(Type.LINEAR_SCALE, prompt, null, null, new int[]{scaleLowerBound, scaleUpperBound}, null, handler));
      return handler;
    }
    @Override
    public CompletableFuture<Integer> getInt(String prompt) {
      return getInt(prompt, 0);
    }

    private String read() throws java.io.IOException {
      return reader.readLine();
    }

    private int readBoundedInt(int min, int max) throws java.io.IOException {
      while (true) {
        try {
          int i = Integer.parseInt(read());
          if (i >= min && i <= max) {
            return i;
          }
        } catch (NumberFormatException e) {}
        System.out.println("Enter an integer between " + min + " and " + max);
      }
    }

    private boolean readTrueFalse() throws java.io.IOException {
      while (true) {
        System.out.println("Enter true/false");
        String str = read().toLowerCase();
        if (str.equals("t") || str.equals("true")) {
          return true;
        } else if (str.equals("f") || str.equals("false")) {
          return false;
        }
      }
    }

    private static class PairList {
      List<String> first;
      List<String> second;
      PairList(List<String> a, List<String> b) { first = a; second = b; }
    }

    private enum Type { PRINT, STRING, INT, DATE, STRING_LIST, MATCH, RADIO, CHECKBOX, TRUE_FALSE, LINEAR_SCALE }

    private static class Entry {
      Type type;
      String prompt;
      String autoFillString;
      List<String> listOptions;
      Object extra;
      Object extra2;
      CompletableFuture handler;
      Entry(Type t, String p, String a, List<String> list, Object ex, Object ex2, CompletableFuture h) {
        type = t; prompt = p; autoFillString = a; listOptions = list; extra = ex; extra2 = ex2; handler = h;
      }
    }

    private void handlePrint(Entry e) {
      System.out.println(e.prompt);
    }

    private void handleString(Entry e) throws java.io.IOException {
      System.out.println(e.prompt);
      System.out.println("Enter a string");
      if (e.autoFillString != null && e.autoFillString.length() != 0) {
        System.out.println("Existing line: " + e.autoFillString);
        System.out.println("Enter a replacement, or enter nothing to keep");
        String str = read();
        if (str.length() == 0) {
          ((CompletableFuture<String>)e.handler).complete((String)e.autoFillString);
        } else {
          ((CompletableFuture<String>)e.handler).complete(str);
        }
        } else {
        ((CompletableFuture<String>)e.handler).complete(read());
      }
    }

    private void handleInt(Entry e) throws java.io.IOException {
      System.out.println(e.prompt);
      if (e.extra instanceof Integer && ((Integer)e.extra) != 0) {
        System.out.println("Existing entry: " + e.extra);
        System.out.println("Enter a number, or enter nothing to keep");
        while (true) {
          String str = read();
          if (str.length() == 0) {
            ((CompletableFuture<Integer>)e.handler).complete((Integer)e.extra);
            break;
          } else {
            try {
              ((CompletableFuture<Integer>)e.handler).complete(Integer.parseInt(str));
              break;
            } catch (NumberFormatException ex) {
              System.out.println("Enter a number, or enter nothing to keep");
            }
          }
        }
      } else {
        while (true) {
          try {
            ((CompletableFuture<Integer>)e.handler).complete(Integer.parseInt(read()));
            break;
          } catch (NumberFormatException ex) {
            System.out.println("Enter a number");
          }
        }
      }
    }

    private void handleDate(Entry e) throws java.io.IOException {
      System.out.println(e.prompt);
      SimpleDateFormat fmt = (SimpleDateFormat)e.extra2;
      while (true) {
          try {
          ((CompletableFuture<java.util.Date>)e.handler).complete(fmt.parse(read()));
          break;
        } catch (Exception ex) {
          System.out.println("Enter a date of format " + fmt.toPattern());
        }
      }
    }

    private void handleStringList(Entry e) throws java.io.IOException {
      System.out.println(e.prompt);
      List<String> auto = e.listOptions;
      if (auto != null && auto.size() != 0) {
        System.out.println("A list is already present:");
        for (String s : auto) System.out.println(s);
        System.out.println("Do you want to enter a new one?");
        if (!readTrueFalse()) {
          ((CompletableFuture<java.util.List<String>>)e.handler).complete(auto);
          return;
        }
      }
      System.out.println("Enter each on a new line. Enter a blank line to stop.");
      ArrayList<String> list = new ArrayList<>();
      while (true) {
        String str = read();
        if (str.length() == 0) {
            if (list.size() == 0) {
            System.out.println("Enter at least one line");
          } else {
            ((CompletableFuture<java.util.List<String>>)e.handler).complete(list);
            break;
          }
        } else {
          list.add(str);
        }
      }
    }

    private void handleMatch(Entry e) throws java.io.IOException {
      System.out.println(e.prompt);
      PairList pl = (PairList)e.extra;
      List<Character> alphabet = Arrays.asList(new Character[]{'a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r','s','t','u','v','w','x','y','z'});
      System.out.println("Match the two lists together by entering letter pairs, i.e. \"c:f\"");
      System.out.println("First List:");
      for (int i = 0; i < pl.first.size(); i++) {
        System.out.println(alphabet.get(i) + ") " + pl.first.get(i));
      }
      System.out.println("Second List:");
      for (int i = 0; i < pl.second.size(); i++) {
        System.out.println(alphabet.get(i) + ") " + pl.second.get(i));
      }
      ArrayList<Pair<Character, Character>> pairLists = new ArrayList<>();
      while (true) {
        String str = read();
        if (str.length() == 3 && str.charAt(1) == ':') {
          Character first = str.charAt(0);
          Character second = str.charAt(2);
          if (alphabet.contains(first) && alphabet.indexOf(first) < pl.first.size() && alphabet.contains(second) && alphabet.indexOf(second) < pl.first.size()) {
            boolean valid = true;
            for (Pair pair : pairLists) {
              if (pair.getFirst() == first || pair.getSecond() == second) {
                valid = false;
                break;
              }
            }
            if (valid) {
              pairLists.add(new Pair<>(first, second));
                if (pairLists.size() == pl.first.size()) {
                ((CompletableFuture<java.util.List<Pair<Character, Character>>>)e.handler).complete(pairLists);
                break;
              }
            } else {
              System.out.println("Cannot have duplicate pairLists");
            }
            continue;
          }
        }
        System.out.println("Match the two lists together by entering letter pairs, i.e. \"c:f\"");
      }
    }

    private void handleRadio(Entry e) throws java.io.IOException {
      System.out.println(e.prompt);
      System.out.println("Select one from the options below:");
      for (int i = 0; i < e.listOptions.size(); i++) {
        System.out.println((i+1) + ") " + e.listOptions.get(i));
      }
      ((CompletableFuture<Integer>)e.handler).complete(readBoundedInt(1, e.listOptions.size()) - 1);
    }

    private void handleCheckbox(Entry e) throws java.io.IOException {
      System.out.println(e.prompt);
      System.out.println("Enter a number to select it (can select multiple), or enter nothing to finish:");
      for (int i = 0; i < e.listOptions.size(); i++) System.out.println((i+1) + ") " + e.listOptions.get(i));
      ArrayList<Integer> selections = new ArrayList<>();
      while (true) {
        String str = read();
        if (str.length() == 0) {
          if (selections.size() == 0) {
            System.out.println("Must select at least one option");
          } else {
            break;
          }
        } else {
          try {
            int i = Integer.parseInt(str);
            if (i < 1 || i > e.listOptions.size()) {
              System.out.println("Not one of the options");
            } else if (selections.contains(i-1)) {
              System.out.println("Already selected");
            } else {
              selections.add(i-1);
            }
          } catch (NumberFormatException ex) {
            System.out.println("Must be a number");
          }
        }
      }
      ((CompletableFuture<java.util.List<Integer>>)e.handler).complete(selections);
    }

    private void handleTrueFalse(Entry e) throws java.io.IOException {
      System.out.println(e.prompt);
      ((CompletableFuture<Boolean>)e.handler).complete(readTrueFalse());
    }

    private void handleLinearScale(Entry e) throws java.io.IOException {
      System.out.println(e.prompt);
      int[] bounds = (int[])e.extra;
      System.out.println("Enter a number between " + bounds[0] + " and " + bounds[1]);
      ((CompletableFuture<Integer>)e.handler).complete(readBoundedInt(bounds[0], bounds[1]));
    }

    @Override
    public void present() {
      System.out.println();
      try {
        for (Entry e : entries) {
          switch (e.type) {
            case PRINT:
              handlePrint(e);
              break;
            case STRING:
              handleString(e);
              break;
            case INT:
              handleInt(e);
              break;
            case DATE:
              handleDate(e);
              break;
            case STRING_LIST:
              handleStringList(e);
              break;
            case MATCH:
              handleMatch(e);
              break;
            case RADIO:
              handleRadio(e);
              break;
            case CHECKBOX:
              handleCheckbox(e);
              break;
            case TRUE_FALSE:
              handleTrueFalse(e);
              break;
            case LINEAR_SCALE:
              handleLinearScale(e);
              break;
          }
        }
        clear();
      } catch (java.io.IOException e) {
        System.out.println("IOException!");
        e.printStackTrace();
      }
    }
}
