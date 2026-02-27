
import java.util.HashMap;
import java.util.List;

class CNF {
    private final List<List<String>> clauses;
    // A list of lists of strings, each string is either an atom or the negation of an atom
    private HashMap<String,Integer[]> atoms;
    /*  The list of atomic propositions, they are stored by key, the first part of the store 
    list is for non inverted and second is for inverted, this can be used as a heuristic for
    deciding whether to make a variable true or false when testing, we can always pick the flip to maximise the number removed */
    public CNF(List<List<String>> clauses) {

        this.clauses = clauses;
        Integer[] newTrue = {1,0};
        Integer[] newFalse = {0,1};
        boolean alreadyAdded;
        boolean isInvert;

        for (List<String> clause : this.clauses) {

            for (String atom : clause) {

                alreadyAdded = false;
                isInvert = false;

                for (String  atomCheck :  atoms.keySet()) {
                    if (atom.substring(atom.length()-1).equals(atomCheck)) {
                        alreadyAdded = true;
                    }
                    // Checks if the last digit has been seen before
                    if (atom.substring(0).equals("N")) {
                        isInvert = true;
                    } 
                    // Checks if the first digit is N making the statment an inverse
                }

                if (!alreadyAdded && !isInvert) {
                        this.atoms.put(atom, newTrue);
                } else if (!alreadyAdded && isInvert) {
                        this.atoms.put(atom, newFalse);
                } else if (alreadyAdded && !isInvert) {
                    String letter = atom.substring(atom.length()-1);
                    Integer[] lis = atoms.get(letter);
                    lis[0] = lis[0] + 1;
                    atoms.put(letter,lis);
                } else if (alreadyAdded && !isInvert) {
                    String letter = atom.substring(atom.length()-1);
                    Integer[] lis = atoms.get(letter);
                    lis[1] = lis[1] + 1;
                    atoms.put(letter,lis);
                }

            }
        }
    }
    /*  Initializer method, could use the sorting method to pre-set any individual 
    statements and return true for a clause if it contains A OR NOT A */
    public String getMax(HashMap<String,Integer[]> atoms) {
        int max = 0;
        String next = "This will be an error code";
        for (String atom: atoms.keySet()) {
            int k = atoms.get(atom)[0]+ atoms.get(atom)[1];
            if ( k > max) {
                next = atom;
                max = k;
            }
        }
        return next;
    }
    // Returns the most frequent atom from a hashmap of atoms to their commonality
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public boolean checkSAT(boolean isSAT, List<List<String>> clauses, HashMap<String,Integer[]> localAtoms) {
        if (!clauses.isEmpty()) {
            if (checkForEmpty(clauses) && !localAtoms.isEmpty()) {
                String currentMax = getMax(localAtoms);
                boolean isInv = (localAtoms.get(currentMax)[0] > localAtoms.get(currentMax)[1]);
                HashMap<String,Integer[]> nextAtoms = new HashMap();
                localAtoms.putAll(nextAtoms);
                nextAtoms.remove(currentMax); 
                isSAT = checkSAT(isSAT, filterByVar(currentMax, isInv, clauses), nextAtoms);
                if (!isSAT){
                    isSAT = checkSAT(isSAT, filterByVar(currentMax, !isInv, clauses), nextAtoms);
                }
                return isSAT;
            }
            return isSAT;
        } 
        return true;
    }
    /* Takes an input of a pre-defined boolean which should be initially false and the set of atoms
     * Finds the current most common atom, implements its most common value on a copy of the input hashmap
     * Check if the list is either empty, returning true or features an empty clause returning false
     * Set the initial boolean equal to the checkSAT() of our initial boolean and the newly filtered list
     * If it didn't return true do the same with the inverse value
     */
    public List<List<String>> filterByVar(String atom, boolean truth, List<List<String>> clauses) {
        String charRemoveClause = (truth) ? atom : "N" + atom;
        String charRemoveAtom = (truth) ? "N" + atom : atom;
        boolean remAtom;
        for (int clauseIndex = 0; clauseIndex < clauses.size(); clauseIndex++) {
            remAtom = false;
            for (int atomIndex = 0; clauseIndex < clauses.get(clauseIndex).size(); atomIndex++) {
                if (clauses.get(clauseIndex).get(atomIndex) == null ? charRemoveClause == null : clauses.get(clauseIndex).get(atomIndex).equals(charRemoveClause)) {
                    remAtom = true;
                } else if (clauses.get(clauseIndex).get(atomIndex) == null ? charRemoveAtom == null : clauses.get(clauseIndex).get(atomIndex).equals(charRemoveAtom)) {
                    clauses.get(clauseIndex).remove(atomIndex);
                    atomIndex--;
                }
            }
            if (remAtom) {
                clauses.remove(clauseIndex);
                clauseIndex--;
            }
        }
        return clauses;
    }
    private boolean checkForEmpty(List<List<String>> clauses) {
        boolean emptyExists = false;
        for (List<String> clause : clauses) {
            emptyExists = (clause.isEmpty()) ? true : emptyExists;
        }
        return emptyExists;
    }
}