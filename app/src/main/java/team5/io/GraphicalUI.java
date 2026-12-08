package team5.io;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.CompletableFuture;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.SwingUtilities;

import team5.Pair;



public class GraphicalUI extends UserInterface {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    private final List<Entry> entries = new ArrayList<>();
    private final Map<Entry, JComponent> components = new LinkedHashMap<>();
    private final Map<Entry, CompletableFuture<?>> handlers = new LinkedHashMap<>();

    public GraphicalUI() {
        DATE_FORMAT.setTimeZone(TimeZone.getDefault());
        DATE_FORMAT.setLenient(false);
    }

    public void print(String text) {
        entries.add(new Entry(Type.PRINT, text));
    }

    public CompletableFuture<String> addStringPrompt(String prompt) {
        return getString(prompt, "");
    }

    public CompletableFuture<String> getString(String prompt, String autoFillString) {
        Entry e = new Entry(Type.STRING, prompt);
        e.defaultText = autoFillString;
        entries.add(e);
        CompletableFuture<String> handler = new CompletableFuture<>();
        handlers.put(e, handler);
        return handler;
    }

    public CompletableFuture<Integer> getInt(String prompt) {
        return getInt(prompt, 0);
    }

    public CompletableFuture<Integer> getInt(String prompt, int autoFillInt) {
        Entry e = new Entry(Type.INT, prompt);
        e.defaultText = Integer.toString(autoFillInt);
        entries.add(e);
        CompletableFuture<Integer> handler = new CompletableFuture<>();
        handlers.put(e, handler);
        return handler;
    }

    public CompletableFuture<java.util.Date> getDate(String prompt) {
        Entry e = new Entry(Type.DATE, prompt);
        entries.add(e);
        CompletableFuture<java.util.Date> handler = new CompletableFuture<>();
        handlers.put(e, handler);
        return handler;
    }

    public CompletableFuture<java.util.List<String>> getStringList(String prompt) {
        return getStringList(prompt, List.of());
    }

    public CompletableFuture<java.util.List<String>> getStringList(String prompt, List<String> autoFillList) {
        Entry e = new Entry(Type.STRING_LIST, prompt);
        e.defaultText = String.join(", ", autoFillList);
        entries.add(e);
        CompletableFuture<java.util.List<String>> handler = new CompletableFuture<>();
        handlers.put(e, handler);
        return handler;
    }

    public CompletableFuture<java.util.List<Pair<Character, Character>>> getMatch(String prompt, List<String> firstCol, List<String> secondCol) {
        Entry e = new Entry(Type.MATCH, prompt);
        e.matchFirst = firstCol;
        e.matchSecond = secondCol;
        entries.add(e);
        CompletableFuture<java.util.List<Pair<Character, Character>>> handler = new CompletableFuture<>();
        handlers.put(e, handler);
        return handler;
    }

    public CompletableFuture<Integer> getOneChoice(String prompt, List<String> options) {
        Entry e = new Entry(Type.RADIO, prompt);
        e.listOptions = options;
        entries.add(e);
        CompletableFuture<Integer> handler = new CompletableFuture<>();
        handlers.put(e, handler);
        return handler;
    }

    public CompletableFuture<java.util.List<Integer>> getMultipleChoice(String prompt, List<String> options) {
        Entry e = new Entry(Type.CHECKBOX, prompt);
        e.listOptions = options;
        entries.add(e);
        CompletableFuture<java.util.List<Integer>> handler = new CompletableFuture<>();
        handlers.put(e, handler);
        return handler;
    }

    public CompletableFuture<Boolean> getTrueFalse(String prompt) {
        Entry e = new Entry(Type.TRUE_FALSE, prompt);
        entries.add(e);
        CompletableFuture<Boolean> handler = new CompletableFuture<>();
        handlers.put(e, handler);
        return handler;
    }

    public CompletableFuture<Integer> getBoundedInt(String prompt, int scaleLowerBound, int scaleUpperBound) {
        Entry e = new Entry(Type.LINEAR_SCALE, prompt);
        e.lowerBound = scaleLowerBound;
        e.upperBound = scaleUpperBound;
        entries.add(e);
        CompletableFuture<Integer> handler = new CompletableFuture<>();
        handlers.put(e, handler);
        return handler;
    }

    public void showDialog() {
        JFrame owner = new JFrame();
        JDialog dialog = new JDialog(owner, "Questionnaire", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(600, 800);
        dialog.setLocationRelativeTo(null);

        JPanel rows = new JPanel();
        rows.setLayout(new javax.swing.BoxLayout(rows, javax.swing.BoxLayout.Y_AXIS));
        rows.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        components.clear();
        for (Entry e : entries) {
            addPromptRow(rows, e);
        }

        JButton submit = new JButton("Submit");
        submit.addActionListener(e -> handleSubmit(dialog));
        submit.setEnabled(true);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(submit);

        JPanel container = new JPanel(new BorderLayout());
        container.add(new JScrollPane(rows), BorderLayout.CENTER);
        container.add(bottom, BorderLayout.SOUTH);

        dialog.setContentPane(container);
        dialog.setModal(true);
        dialog.setVisible(true);
    }

    private void addPromptRow(JPanel rows, Entry e) {
        JPanel row;
        if (e.type == Type.PRINT) {
            row = new JPanel(new BorderLayout());
        } else {
            row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        }
        row.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(4, 4, 4, 4),
                BorderFactory.createEtchedBorder()));

        JComponent component = createComponentForEntry(e);
        if (e.type == Type.PRINT) {
            if (component != null) {
                setComponentTreeEnabled(component, true);
                row.add(component, BorderLayout.CENTER);
                components.put(e, component);
            } else {
                row.add(new JLabel(e.prompt), BorderLayout.CENTER);
            }
        } else {
            row.add(new JLabel(e.prompt));
            if (component != null) {
                setComponentTreeEnabled(component, true);
                row.add(component);
                components.put(e, component);
            }
        }

        rows.add(row);
        rows.add(new JSeparator());
    }

    private void setComponentTreeEnabled(JComponent component, boolean enabled) {
        component.setEnabled(enabled);

        for (java.awt.Component child : component.getComponents()) {
            child.setEnabled(enabled);
            if (child instanceof JComponent childComponent) {
                setComponentTreeEnabled(childComponent, enabled);
            }
        }
    }

    private javax.swing.JTextField extractTextField(JComponent component) {
        if (component instanceof javax.swing.JTextField) {
            return (javax.swing.JTextField) component;
        }
        if (component instanceof javax.swing.JPanel) {
            for (int i = 0; i < ((javax.swing.JPanel) component).getComponentCount(); i++) {
                java.awt.Component child = ((javax.swing.JPanel) component).getComponent(i);
                if (child instanceof javax.swing.JTextField) {
                    return (javax.swing.JTextField) child;
                }
            }
        }
        throw new IllegalArgumentException("Could not find JTextField in component");
    }

    @SuppressWarnings("unchecked")
    private void handleSubmit(JDialog dialog) {
        try {
            for (Map.Entry<Entry, JComponent> mapEntry : components.entrySet()) {
                Entry e = mapEntry.getKey();
                JComponent component = mapEntry.getValue();

                Object response = collectResponseForEntry(e, component);
                CompletableFuture handler = handlers.get(e);
                if (handler != null) {
                    handler.complete(response);
                }
            }
            dialog.dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Validation error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void execute() {
        runOnEventDispatchThread(this::showDialog);
    }

    @Override
    public void present() {
        runOnEventDispatchThread(this::showDialog);
        clear();
    }

    private Object collectResponseForEntry(Entry e, JComponent component) {
        switch (e.type) {
            case PRINT:
                return null;
            case STRING: {
                javax.swing.JTextField tf = extractTextField(component);
                return tf.getText() == null ? "" : tf.getText();
            }
            case INT: {
                int value = ((Number) ((javax.swing.JSpinner) component).getValue()).intValue();
                return value;
            }
            case DATE: {
                javax.swing.JTextField tf = extractTextField(component);
                String raw = tf.getText().trim();
                if (raw.isEmpty()) {
                    throw new IllegalArgumentException("Please enter a date for: " + e.prompt);
                }
                try {
                    return DATE_FORMAT.parse(raw);
                } catch (Exception ex) {
                    throw new IllegalArgumentException("Invalid date for: " + e.prompt + " (expected yyyy-MM-dd)");
                }
            }
            case STRING_LIST: {
                javax.swing.JTextField tf = extractTextField(component);
                String raw = tf.getText().trim();
                if (raw.isEmpty()) {
                    throw new IllegalArgumentException("Please enter at least one item for: " + e.prompt);
                }
                List<String> list = new ArrayList<>();
                for (String v : raw.split(",")) {
                    String t = v.trim();
                    if (!t.isEmpty()) list.add(t);
                }
                if (list.isEmpty()) {
                    throw new IllegalArgumentException("Please enter at least one item for: " + e.prompt);
                }
                return list;
            }
            case MATCH: {
                javax.swing.JTextField tf = extractTextField(component);
                String raw = tf.getText().trim();
                if (raw.isEmpty()) {
                    throw new IllegalArgumentException("Please enter at least one match for: " + e.prompt);
                }
                List<Pair<Character, Character>> parsed = new ArrayList<>();
                for (String pairText : raw.split(",")) {
                    String trimmed = pairText.trim();
                    if (trimmed.isEmpty()) continue;
                    String[] parts = trimmed.split(":", 2);
                    if (parts.length != 2) throw new IllegalArgumentException("Invalid match format for: " + e.prompt);
                    String left = parts[0].trim();
                    String right = parts[1].trim();
                    if (left.isEmpty() || right.isEmpty()) throw new IllegalArgumentException("Invalid match pair for: " + e.prompt);
                    parsed.add(new Pair<>(left.charAt(0), right.charAt(0)));
                }
                if (parsed.isEmpty()) {
                    throw new IllegalArgumentException("Please enter at least one match for: " + e.prompt);
                }
                return parsed;
            }
            case RADIO: {
                javax.swing.JPanel panel = (javax.swing.JPanel) component;
                for (int i = 0; i < panel.getComponentCount(); i++) if (panel.getComponent(i) instanceof javax.swing.JRadioButton rb && rb.isSelected()) return i;
                return -1;
            }
            case CHECKBOX: {
                javax.swing.JPanel panel = (javax.swing.JPanel) component;
                ArrayList<Integer> selected = new ArrayList<>();
                for (int i = 0; i < panel.getComponentCount(); i++) if (panel.getComponent(i) instanceof javax.swing.JCheckBox cb && cb.isSelected()) selected.add(i);
                return selected;
            }
            case TRUE_FALSE: {
                javax.swing.JPanel panel = (javax.swing.JPanel) component;
                for (int i = 0; i < panel.getComponentCount(); i++) if (panel.getComponent(i) instanceof javax.swing.JRadioButton rb && rb.isSelected()) return i == 0;
                return false;
            }
            case LINEAR_SCALE: {
                int value = ((Number) ((javax.swing.JSpinner) component).getValue()).intValue();
                int lower = e.lowerBound == null ? Integer.MIN_VALUE : e.lowerBound;
                int upper = e.upperBound == null ? Integer.MAX_VALUE : e.upperBound;
                if (value < lower || value > upper) throw new IllegalArgumentException("Please enter a value between " + lower + " and " + upper + " for: " + e.prompt);
                return value;
            }
        }
        return null;
    }

    private JComponent createComponentForEntry(Entry e) {
        switch (e.type) {
            case PRINT: {
                javax.swing.JTextArea ta = new javax.swing.JTextArea();
                ta.setEditable(false);
                ta.setLineWrap(true);
                ta.setWrapStyleWord(true);
                ta.setText(e.prompt == null ? "" : e.prompt);
                ta.setCaretPosition(0);
                ta.setBackground(new javax.swing.JLabel().getBackground());
                ta.setBorder(BorderFactory.createEmptyBorder(4,4,4,4));
                javax.swing.JScrollPane sp = new javax.swing.JScrollPane(ta);
                sp.setPreferredSize(new java.awt.Dimension(520, 80));
                sp.setBorder(BorderFactory.createEmptyBorder());
                return sp;
            }
            case STRING: {
                javax.swing.JTextField tf = new javax.swing.JTextField(30);
                tf.setText(e.defaultText == null ? "" : e.defaultText);
                return tf;
            }
            case INT: {
                int defaultValue = 0;
                try { defaultValue = Integer.parseInt(e.defaultText); } catch (Exception ex) {}
                javax.swing.JSpinner spinner = new javax.swing.JSpinner(new javax.swing.SpinnerNumberModel(defaultValue, Integer.MIN_VALUE, Integer.MAX_VALUE, 1));
                ((javax.swing.JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setColumns(8);
                return spinner;
            }
            case DATE: {
                javax.swing.JPanel panel = new javax.swing.JPanel(new BorderLayout());
                javax.swing.JTextField tf = new javax.swing.JTextField(12);
                panel.add(tf, BorderLayout.CENTER);
                javax.swing.JLabel hint = new javax.swing.JLabel("(" + DATE_FORMAT.toPattern() + ")");
                hint.setFont(hint.getFont().deriveFont(java.awt.Font.ITALIC, 10));
                hint.setForeground(java.awt.Color.GRAY);
                panel.add(hint, BorderLayout.EAST);
                return panel;
            }
            case STRING_LIST: {
                javax.swing.JPanel panel = new javax.swing.JPanel(new BorderLayout());
                javax.swing.JTextField tf = new javax.swing.JTextField(30);
                tf.setText(e.defaultText == null ? "" : e.defaultText);
                panel.add(tf, BorderLayout.CENTER);
                javax.swing.JLabel hint = new javax.swing.JLabel("(comma-separated)");
                hint.setFont(hint.getFont().deriveFont(java.awt.Font.ITALIC, 10));
                hint.setForeground(java.awt.Color.GRAY);
                panel.add(hint, BorderLayout.SOUTH);
                return panel;
            }
            case MATCH: {
                javax.swing.JPanel panel = new javax.swing.JPanel(new BorderLayout(8, 8));
                javax.swing.JTextField tf = new javax.swing.JTextField(36);
                String autofill = buildAutofillText(e.matchFirst, e.matchSecond);
                if (!autofill.isEmpty()) tf.setText(autofill);
                panel.add(tf, BorderLayout.CENTER);
                javax.swing.JLabel hint = new javax.swing.JLabel("Enter pairs like a:b, c:d");
                hint.setFont(hint.getFont().deriveFont(java.awt.Font.ITALIC, 10));
                hint.setForeground(java.awt.Color.GRAY);
                panel.add(hint, BorderLayout.SOUTH);
                return panel;
            }
            case RADIO: {
                javax.swing.JPanel optionsPanel = new javax.swing.JPanel(new java.awt.GridLayout(0,1,0,5));
                javax.swing.ButtonGroup group = new javax.swing.ButtonGroup();
                for (int i=0;i<e.listOptions.size();i++){
                    javax.swing.JRadioButton radio = new javax.swing.JRadioButton(e.listOptions.get(i));
                    if (i==0) radio.setSelected(true);
                    group.add(radio);
                    optionsPanel.add(radio);
                }
                return optionsPanel;
            }
            case CHECKBOX: {
                javax.swing.JPanel optionsPanel = new javax.swing.JPanel(new FlowLayout(FlowLayout.LEFT));
                for (String option : e.listOptions) optionsPanel.add(new javax.swing.JCheckBox(option));
                return optionsPanel;
            }
            case TRUE_FALSE: {
                javax.swing.JPanel optionsPanel = new javax.swing.JPanel(new java.awt.GridLayout(0,1,0,5));
                javax.swing.ButtonGroup group = new javax.swing.ButtonGroup();
                javax.swing.JRadioButton t = new javax.swing.JRadioButton("True");
                javax.swing.JRadioButton f = new javax.swing.JRadioButton("False");
                t.setSelected(true);
                group.add(t); group.add(f);
                optionsPanel.add(t); optionsPanel.add(f);
                return optionsPanel;
            }
            case LINEAR_SCALE: {
                int lower = e.lowerBound == null ? 0 : e.lowerBound;
                int upper = e.upperBound == null ? 10 : e.upperBound;
                javax.swing.JSpinner spinner = new javax.swing.JSpinner(new javax.swing.SpinnerNumberModel(lower, lower, upper, 1));
                javax.swing.JSpinner.NumberEditor editor = new javax.swing.JSpinner.NumberEditor(spinner);
                spinner.setEditor(editor);
                javax.swing.JFormattedTextField textField = editor.getTextField();
                textField.setColumns(8);
                javax.swing.text.NumberFormatter formatter = (javax.swing.text.NumberFormatter) textField.getFormatter();
                formatter.setMinimum(lower);
                formatter.setMaximum(upper);
                formatter.setAllowsInvalid(false);
                formatter.setCommitsOnValidEdit(true);
                return spinner;
            }
        }
        return null;
    }

    private String buildAutofillText(List<String> firstCol, List<String> secondCol) {
        if (firstCol == null || secondCol == null || firstCol.isEmpty() || secondCol.isEmpty()) return "";
        int pairCount = Math.min(firstCol.size(), secondCol.size());
        List<String> pairs = new ArrayList<>();
        for (int i=0;i<pairCount;i++){
            String left = firstCol.get(i).trim();
            String right = secondCol.get(i).trim();
            if (left.isEmpty() || right.isEmpty()) continue;
            pairs.add(left + ":" + right);
        }
        return String.join(", ", pairs);
    }

    private void runOnEventDispatchThread(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
            
            return;
        }

        try {
            SwingUtilities.invokeAndWait(action);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void clear() {
        entries.clear();
        components.clear();
    }
    

    private static class Entry {
        Type type;
        String prompt;
        String defaultText;
        List<String> listOptions;
        List<String> matchFirst;
        List<String> matchSecond;
        Integer lowerBound;
        Integer upperBound;
        Entry(Type t, String p) { type = t; prompt = p; }
    }

    private enum Type { PRINT, STRING, INT, DATE, STRING_LIST, MATCH, RADIO, CHECKBOX, TRUE_FALSE, LINEAR_SCALE }



}