public class Value implements Comparable<Value> {
    private double theNumber;    // the number being stored

    // Constructor.  Stores a number.
    public Value(double n) {
        theNumber = n;
    }

    // Returns the number stored.
    public double getKey() {
        return theNumber;
    }

    // Stores a number.
    public void setKey(double key) {
        theNumber = key;
    }

    // Compares this Value to another, based on their stored numbers.
    // Returns a negative integer if this Value's number is less; 0 if
    // the numbers are equal; a positive integer if this Value's
    // number is greater.
    @Override
    public int compareTo(Value e) {
        double otherNumber = ((Value) e).theNumber;
        if (theNumber < otherNumber)
            return -1;
        else if (theNumber == otherNumber)
            return 0;
        else
            return 1;
    }

    // Returns the String representation of the stored number.
    public String toString() {
        return Double.toString(theNumber);
    }
}