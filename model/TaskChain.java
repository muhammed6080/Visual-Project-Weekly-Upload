package model;

import java.util.ArrayList;

public class TaskChain {

    //Sonuç kodları
    public static final int ACCEPTED = 0;
    public static final int COMPLETE = 1;
    public static final int NEED_NUMBER = 2;
    public static final int NEED_OPERATOR = 3;
    public static final int NOT_EXACT = 4;
    public static final int NEGATIVE = 5;
    public static final int OVER_TARGET = 6;
    public static final int WRONG_LETTER = 7;
    public static final int NOT_TARGET = 8;

    private String mode;
    private int targetValue;
    private String targetWord;
    private int targetCount;
    private ArrayList<TrashItem> items;
    private ArrayList<String> tokens;
    private int currentResult;
    private int numberCount;
    private int letterIndex;
    private int pickedCount;
    private boolean onlyGrows;
    private boolean prefilled;

    public TaskChain(String mode, int targetValue, String targetWord, int targetCount, boolean onlyGrows) {
        this.mode = mode;
        this.targetValue = targetValue;
        this.targetWord = targetWord;
        this.targetCount = targetCount;
        this.items = new ArrayList<>();
        this.tokens = new ArrayList<>();
        this.onlyGrows = onlyGrows;
        this.currentResult = 0;
        this.numberCount = 0;
        this.letterIndex = 0;
        this.pickedCount = 0;
        this.prefilled = false;
    }

    public int getElementCount() {
        return tokens.size();
    }

    public int getNumberCount() {
        return numberCount;
    }

    public boolean expectsOperator() {
        if (mode.equals("MATH") && tokens.size() % 2 == 1) {
            return true;
        }
        return false;
    }

    public String getNextLetter() {
        if (mode.equals("WORD") && targetWord != null && letterIndex < targetWord.length()) {
            return "" + targetWord.charAt(letterIndex);
        }
        return "";
    }

    public boolean isComplete() {
        if (mode.equals("MATH")) {
            return numberCount >= 2 && currentResult == targetValue;
        } else if (mode.equals("WORD")) {
            return targetWord != null && targetWord.length() > 0 && letterIndex >= targetWord.length();
        } else if (mode.equals("PICK")) {
            return pickedCount >= targetCount;
        }
        return false;
    }

    public int tryAdd(TrashItem item) {
        if (mode.equals("MATH")) {
            if (expectsOperator()) {
                if (!item.getKind().equals("OPERATOR")) {
                    return NEED_OPERATOR;
                }
                items.add(item);
                tokens.add(item.getLabel());
                return ACCEPTED;
            }

            if (!item.getKind().equals("NUMBER")) {
                return NEED_NUMBER;
            }

            int val = item.getValue();
            int newResult;

            if (numberCount == 0) {
                newResult = val;
            } else {
                String op = tokens.get(tokens.size() - 1);

                if (op.equals("+")) {
                    newResult = currentResult + val;
                } else if (op.equals("-") || op.equals("–")) {
                    newResult = currentResult - val;
                    if (newResult < 0) {
                        return NEGATIVE;
                    }
                } else if (op.equals("x") || op.equals("×")) {
                    newResult = currentResult * val;
                } else if (op.equals(":")) {
                    if (val == 0 || currentResult % val != 0) {
                        return NOT_EXACT;
                    }
                    newResult = currentResult / val;
                } else {
                    return NEED_OPERATOR;
                }
            }

            if (onlyGrows && newResult > targetValue) {
                return OVER_TARGET;
            }

            items.add(item);
            tokens.add(item.getLabel());
            currentResult = newResult;
            numberCount++;

            if (isComplete()) {
                return COMPLETE;
            }
            return ACCEPTED;

        } else if (mode.equals("WORD")) {
            if (!item.getLabel().equals(getNextLetter())) {
                return WRONG_LETTER;
            }

            items.add(item);
            tokens.add(item.getLabel());
            letterIndex++;

            if (isComplete()) {
                return COMPLETE;
            }
            return ACCEPTED;

        } else if (mode.equals("PICK")) {
            if (!item.isTarget()) {
                return NOT_TARGET;
            }

            items.add(item);
            tokens.add(item.getLabel());
            pickedCount++;

            if (isComplete()) {
                return COMPLETE;
            }
            return ACCEPTED;
        }

        return NOT_TARGET;
    }

    public int addVirtualOperator(String op) {
        if (!expectsOperator()) {
            return NEED_NUMBER;
        }
        items.add(null);
        tokens.add(op);
        return ACCEPTED;
    }

    public void prefillLetter() {
        if (mode.equals("WORD") && targetWord != null && targetWord.length() > 0) {
            items.add(null);
            tokens.add("" + targetWord.charAt(0));
            letterIndex = 1;
            prefilled = true;
        }
    }

    public TrashItem undo() {
        if (tokens.isEmpty() || (prefilled && tokens.size() == 1)) {
            return null;
        }
        tokens.remove(tokens.size() - 1);
        TrashItem removedItem = items.remove(items.size() - 1);

        // tüm sayaçlar ve ara sonuçlar sıfırla
        currentResult = 0;
        numberCount = 0;
        letterIndex = 0;
        pickedCount = 0;

        //Kalan tokens listesini tekrar dolaşır
        if (mode.equals("MATH")) {
            for (int i = 0; i < tokens.size(); i++) {
                if (i % 2 == 0) {
                    int val = Integer.parseInt(tokens.get(i));
                    if (i == 0) {
                        currentResult = val;
                    } else {
                        String op = tokens.get(i - 1);
                        if (op.equals("+")) {
                            currentResult = currentResult + val;
                        } else if (op.equals("-") || op.equals("–")) {
                            currentResult = currentResult - val;
                        } else if (op.equals("x") || op.equals("×")) {
                            currentResult = currentResult * val;
                        } else if (op.equals(":")) {
                            currentResult = currentResult / val;
                        }
                    }
                    numberCount++;
                }
            }
        } else if (mode.equals("WORD")) {
            letterIndex = tokens.size();
        } else if (mode.equals("PICK")) {
            pickedCount = tokens.size();
        }

        return removedItem;
    }

    public String getDisplayText() {
        StringBuilder sb = new StringBuilder();

        if (mode.equals("MATH")) {
            int running = 0;
            for (int i = 0; i < tokens.size(); i++) {
                if (i > 0) {
                    sb.append(" ");
                }

                if (i % 2 == 0) {
                    int val = Integer.parseInt(tokens.get(i));
                    if (i == 0) {
                        running = val;
                        sb.append(val);
                    } else {
                        String op = tokens.get(i - 1);
                        if (op.equals("+")) {
                            running = running + val;
                        } else if (op.equals("-") || op.equals("–")) {
                            running = running - val;
                        } else if (op.equals("x") || op.equals("×")) {
                            running = running * val;
                        } else if (op.equals(":")) {
                            running = running / val;
                        }
                        sb.append(val).append(" = ").append(running);
                    }
                } else {
                    sb.append(tokens.get(i));
                }
            }
        } else if (mode.equals("WORD")) {
            if (targetWord != null) {
                for (int i = 0; i < targetWord.length(); i++) {
                    if (i > 0) {
                        sb.append(" ");
                    }
                    if (i < tokens.size()) {
                        sb.append(tokens.get(i));
                    } else {
                        sb.append("_");
                    }
                }
            }
        } else if (mode.equals("PICK")) {
            for (int i = 0; i < targetCount; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                if (i < tokens.size()) {
                    sb.append(tokens.get(i));
                } else {
                    sb.append("_");
                }
            }
        }

        return sb.toString();
    }

}
