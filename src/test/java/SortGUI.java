import com.github.maxpesh.InsertionSort;
import com.github.maxpesh.Sorter;

import javax.swing.*;
import javax.swing.border.EtchedBorder;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.PlainDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.lang.reflect.InvocationTargetException;
import java.text.Format;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Random;

public class SortGUI extends JFrame {
    private JCheckBox integersOnly;
    private JTextField randText;
    private ListPanel listPanel;
    private Algorithm algorithm = Algorithm.INSERT;

    public SortGUI(String title) {
        super(title);
        makeContentPane();
    }

    public static void main(String[] args) {
        JFrame gui = new SortGUI("Sorting Demo");
        gui.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        gui.pack();
        gui.setVisible(true);
    }

    // Creates and lays out the internal components of the Sort Demo.
    private void makeContentPane() {
        // Create the four main panels.
        JPanel algPanel = makeAlgorithmPanel();
        JPanel randPanel = makeRandomPanel();
        JPanel csPanel = makeClearSortPanel();
        listPanel = new ListPanel(NumberFormat.getInstance());
        // Layout the panels.
        Container contentPane = getContentPane();
        GridBagLayout gb = new GridBagLayout();
        GridBagConstraints gc = new GridBagConstraints();
        contentPane.setLayout(gb);
        gc.weightx = 0.5;
        gc.weighty = 0.5;
        gc.fill = GridBagConstraints.BOTH;
        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 2;
        gb.setConstraints(algPanel, gc);
        contentPane.add(algPanel);
        gc.gridwidth = 1;
        gc.gridx = 2;
        gc.gridheight = 2;
        gb.setConstraints(listPanel, gc);
        contentPane.add(listPanel);
        gc.gridx = 0;
        gc.gridy = 1;
        gc.gridheight = 1;
        gb.setConstraints(randPanel, gc);
        contentPane.add(randPanel);
        gc.gridx = 1;
        gc.gridy = 1;
        gb.setConstraints(csPanel, gc);
        contentPane.add(csPanel);
    }

    // Algorithm selection panel.  Has radio buttons for choosing the
    // sorting algorithm and a checkbox for restricting the input to
    // integers.
    private JPanel makeAlgorithmPanel() {
        JRadioButton[] algButtons;
        ButtonGroup group;

        JPanel panel = new JPanel();
        ActionListener algListener = new AlgorithmListener();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        group = new ButtonGroup();
        algButtons = new JRadioButton[Algorithm.SORTERS.length];
        // Create a button for each sorting algorithm.
        for (int i = 0; i < Algorithm.SORTERS.length; i++) {
            algButtons[i] = new JRadioButton(Algorithm.SORTERS[i].name);
            // Register name and action listener.
            algButtons[i].setActionCommand(Algorithm.SORTERS[i].name);
            algButtons[i].addActionListener(algListener);
            // Add button to the button group and the panel.
            group.add(algButtons[i]);
            panel.add(algButtons[i]);
        }
        // Select the first one (Insertion Sort).
        algButtons[0].setSelected(true);
        // Create a checkbox for restricting the input to integers.
        integersOnly = new JCheckBox("Restrict to Integers");
        integersOnly.addItemListener(new IntegerListener());
        panel.add(integersOnly);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(EtchedBorder.RAISED), "Pick an Algorithm"));
        return panel;
    }

    // Random input generation panel.  Has an input box for the number
    // of inputs to generate and a button to fire the listener to
    // generate the inputs.
    private JPanel makeRandomPanel() {
        // Create layout panels.
        JPanel panel = new JPanel();
        JPanel subpanel = new JPanel();
        subpanel.setLayout(new BoxLayout(subpanel, BoxLayout.X_AXIS));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        // Create internal components.
        JLabel randLabel = new JLabel("How Many?");
        randText = new JTextField(3);
        JButton randButton = new JButton("Generate Numbers");
        // Register listeners.
        randButton.addActionListener(new RandomListener());
        randText.addActionListener(new RandomListener());
        // Add components to panels.
        subpanel.add(randLabel);
        subpanel.add(randText);
        panel.add(subpanel);
        panel.add(randButton);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(EtchedBorder.RAISED), "Make random numbers?"));
        return panel;
    }

    // Clear/Sort panel.  Has one button to clear the list and one
    // button to sort it.
    private JPanel makeClearSortPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton clear = new JButton("Clear List");
        clear.addActionListener(new ClearListener());
        JButton sort = new JButton("Sort List");
        sort.addActionListener(new SortListener());
        panel.add(clear);
        panel.add(sort);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(EtchedBorder.RAISED), "Manipulate List"));
        return panel;
    }

    // Typesafe enum for sorting algorithms.
    private static class Algorithm {
        public static final Algorithm INSERT = new Algorithm("InsertionSort", InsertionSort.class);
        public static final Algorithm[] SORTERS = {INSERT};
        final public String name;
        final public Class factory;

        private Algorithm(String name, Class factory) {
            this.name = name;
            this.factory = factory;
        }

        public String toString() {
            return name;
        }
    }

    private static class ListPanel extends JPanel {
        private String title = "List Panel";
        private int numcols = 10;
        private Format format;
        private ValidatedTextField text;
        private JList list;
        private DefaultListModel listModel;
        private JButton addButton;
        private JButton removeButton;
        private JButton upButton;
        private JButton downButton;

        // Makes a new list panel with the title title and a the formatter
        // format.
        public ListPanel(String title, Format format) {
            this.format = format;
            this.title = title;
            makeContentPane();
        }

        // Uses the default title and use format as a formatter.
        public ListPanel(Format format) {
            this.format = format;
            makeContentPane();
        }

        private void makeContentPane() {
            text = new ValidatedTextField(numcols, format);
            listModel = new DefaultListModel();

            list = new JList(listModel);
            list.setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
            JScrollPane scroller = new JScrollPane(list);
            addButton = new JButton("Add");
            removeButton = new JButton("Remove");
            upButton = new JButton("Up");
            downButton = new JButton("Down");
            removeButton.setEnabled(false);
            downButton.setEnabled(false);
            upButton.setEnabled(false);
            text.addActionListener(new AddItemListener());
            addButton.addActionListener(new AddItemListener());
            removeButton.addActionListener(new RemoveItemListener());
            upButton.addActionListener(new MoveUpListener());
            downButton.addActionListener(new MoveDownListener());
            list.addListSelectionListener(ev -> enableBottomButtons(list.getSelectedIndex() > -1));
            JPanel topPane = new JPanel();
            topPane.setLayout(new BoxLayout(topPane, BoxLayout.X_AXIS));
            JPanel bottomPane = new JPanel();
            bottomPane.setLayout(new BoxLayout(bottomPane, BoxLayout.X_AXIS));
            topPane.add(text);
            topPane.add(Box.createHorizontalGlue());
            topPane.add(addButton);
            bottomPane.add(upButton);
            bottomPane.add(downButton);
            bottomPane.add(Box.createHorizontalGlue());
            bottomPane.add(removeButton);
            setLayout(new BorderLayout());
            add(topPane, BorderLayout.NORTH);
            add(scroller, BorderLayout.CENTER);
            add(bottomPane, BorderLayout.SOUTH);
            setBorder(BorderFactory.createTitledBorder
                    (BorderFactory.createEtchedBorder(EtchedBorder.RAISED), title));
        }

        // Enables/disables the up, down and remove buttons.
        private void enableBottomButtons(boolean b) {
            upButton.setEnabled(b);
            downButton.setEnabled(b);
            removeButton.setEnabled(b);
        }

        // Returns the contents of the list as an Object array.
        public Object[] toArray() {
            return listModel.toArray();
        }

        // Appends the array to the contents of the list.
        public void addArray(Object[] array) {
            for (int i = 0; i < array.length; i++)
                listModel.addElement(array[i]);
        }

        // Appends x to the contents of the list.
        public void addElement(Object x) {
            listModel.addElement(x);
        }

        // Empties the list.
        public void clear() {
            listModel.clear();
        }

        // Changes the formatter.
        public void setFormat(Format format) {
            this.format = format;
            text.setFormat(format);
            listModel.clear();
            enableBottomButtons(false);
        }

        private static class ValidatedTextField extends JTextField {
            private Format formatter;

            // Makes a ValidatedTextField cols wide with formatter as its
            // formatter.
            public ValidatedTextField(int cols, Format formatter) {
                super(cols);
                this.formatter = formatter;
            }

            // Parses the text in the field and return an Object.
            public Object getValue() {
                try {
                    return formatter.parseObject(getText());
                } catch (ParseException ex) {
                    return null;
                }
            }

            // Sets the value of the field to the argument.
            public void setValue(Object obj) {
                setText(formatter.format(obj));
            }

            protected Document createDefaultModel() {
                return new ValidatingDocument();
            }

            // Changes the formatter.
            public void setFormat(Format formatter) {
                this.formatter = formatter;
                setDocument(new ValidatingDocument());
            }

            private class ValidatingDocument extends PlainDocument {
                // Make sure that the resulting string complies with the formatter
                // before allowing an insertion.
                public void insertString(int offset, String input, AttributeSet attr)
                        throws BadLocationException {
                    String current = getText(0, getLength());
                    String left = current.substring(0, offset);
                    String right = current.substring(offset);
                    String result = left + input + right;
                    try {
                        formatter.parseObject(result);
                        super.insertString(offset, input, attr);
                    } catch (ParseException e) {
                        Toolkit.getDefaultToolkit().beep();
                        System.err.println("Invalid input: " + input);
                    }
                }
            }
        }

        // Moves the selected items down when the down button is pushed.
        private class MoveDownListener implements ActionListener {
            public void actionPerformed(ActionEvent ev) {
                int min = list.getMinSelectionIndex();
                int max = list.getMaxSelectionIndex();

                if (max < listModel.getSize() - 1) {
                    Object temp = listModel.remove(max + 1);
                    listModel.add(min, temp);
                    list.setSelectionInterval(min + 1, max + 1);
                }
            }
        }

        // Moves the selection up a space when the up button is pressed.
        private class MoveUpListener implements ActionListener {
            public void actionPerformed(ActionEvent ev) {
                int min = list.getMinSelectionIndex();
                int max = list.getMaxSelectionIndex();

                if (min > 0) {
                    Object temp = listModel.remove(min - 1);
                    listModel.add(max, temp);
                    list.setSelectionInterval(min - 1, max - 1);
                }
            }
        }

        // Adds the item in the text field.
        private class AddItemListener implements ActionListener {
            public void actionPerformed(ActionEvent e) {
                if (text.getText().length() > 0) {
                    int index = list.getMaxSelectionIndex();
                    if (index < 0)
                        index = listModel.getSize();
                    else
                        index++;
                    try {
                        listModel.add(index, format.parseObject(text.getText()));
                    } catch (ParseException ex) {
                        Toolkit.getDefaultToolkit().beep();
                    }
                    list.ensureIndexIsVisible(index);
                    text.selectAll();
                    text.requestFocus();
                }
            }
        }

        // Removes the selected item.
        private class RemoveItemListener implements ActionListener {
            public void actionPerformed(ActionEvent e) {
                int min = list.getMinSelectionIndex();
                int max = list.getMaxSelectionIndex();

                listModel.removeRange(min, max);
                if (listModel.getSize() < 1) {
                    enableBottomButtons(false);
                } else {
                    if (min == listModel.getSize())
                        min--;
                    list.setSelectedIndex(min);
                    list.ensureIndexIsVisible(min);
                }
            }
        }
    }

    // Handles the selection of a new algorithm.
    private class AlgorithmListener implements ActionListener {
        public void actionPerformed(ActionEvent ev) {
            String name = ev.getActionCommand();

            // Match the event source to a specific button and set
            // algorithm to the corresponding enum.
            for (int i = 0; i < Algorithm.SORTERS.length; i++)
                if (Algorithm.SORTERS[i].name == name)
                    algorithm = Algorithm.SORTERS[i];
            integersOnly.setEnabled(true);
        }
    }

    // When the selection of integersOnly changes, clears the list and
    // changes its formatter appropriately.
    private class IntegerListener implements ItemListener {
        public void itemStateChanged(ItemEvent ev) {
            if (ev.getStateChange() == ItemEvent.SELECTED) {
                NumberFormat nf = NumberFormat.getInstance();
                nf.setParseIntegerOnly(true);
                listPanel.setFormat(nf);
            } else if (ev.getStateChange() == ItemEvent.DESELECTED) {
                NumberFormat nf = NumberFormat.getInstance();
                nf.setParseIntegerOnly(false);
                listPanel.setFormat(nf);
            }
        }
    }

    // Produces random numbers and adds them to the list.
    private class RandomListener implements ActionListener {
        private Random rand;

        public RandomListener() {
            rand = new Random();
        }

        public void actionPerformed(ActionEvent ev) {
            int count = Integer.parseInt(randText.getText());
            if (integersOnly.isSelected()) {
                for (int i = 0; i < count; i++)
                    listPanel.addElement(Integer.valueOf(rand.nextInt(100000)));
            } else {
                for (int i = 0; i < count; i++)
                    listPanel.addElement(rand.nextDouble());
            }
        }
    }

    // Clears the list when the clear button is pushed.
    private class ClearListener implements ActionListener {
        public void actionPerformed(ActionEvent ev) {
            listPanel.clear();
        }
    }

    // Sorts the list when the sort button is pushed.
    private class SortListener implements ActionListener {
        public void actionPerformed(ActionEvent ev) {
            // Get the contents of the list.
            Object[] objects = listPanel.toArray();
            Number[] numbers = new Number[objects.length];

            // Cast the contents of the list to Number values.
            for (int i = 0; i < objects.length; i++)
                numbers[i] = (Number) objects[i];
            try {
                // We can use the Class object associated with
                // each enum to create the rest of the sorters.
                Sorter sorter = (Sorter) algorithm.factory.getDeclaredConstructor().newInstance();
                // They all require Comparable, so use Value.
                Value[] array = new Value[numbers.length];
                for (int i = 0; i < numbers.length; i++)
                    array[i] = new Value(numbers[i].doubleValue());
                sorter.sort(array);
                // Repopulate the list with the sorted elements.
                listPanel.clear();
                for (int i = 0; i < array.length; i++)
                    listPanel.addElement(array[i].getKey());
            } catch (InstantiationException ex) {
                System.err.println("Couldn't Instantiate a sorter");
            } catch (IllegalAccessException ex) {
                System.err.println("Couldn't Instantiate a sorter");
            } catch (InvocationTargetException | NoSuchMethodException e) {
                System.err.println("Couldn't Instantiate a sorter");
            }
        }
    }
}
