/*
 * Copyright (c) 2026 roit
 * SPDX-License-Identifier: BSD-3-Clause
 */

// Yeah, this code is complete horseshit, I'm too lazy to refactor it right now.

package com.roit.spacedustry.ui;

import arc.Core;
import arc.graphics.Color;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.Seq;
import arc.util.Align;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;

public class SpaceDustryCalcDialog extends BaseDialog {

    private static final int BUILTIN_NOTE_COUNT = 5;

    private final StringBuilder expression = new StringBuilder();
    private Label displayLabel;
    private boolean justComputed = false;

    public SpaceDustryCalcDialog() {
        super(bundle("sd.ui.title"));

        Table content = new Table();

        Runnable showCalc  = () -> { content.clear(); buildCalcPage(content);  };
        Runnable showNotes = () -> { content.clear(); buildNotesPage(content); };

        cont.table(tabs -> {
            tabs.defaults().size(170f, 40f).pad(2f);
            tabs.button(bundle("sd.ui.tab.calc"),  showCalc::run);
            tabs.button(bundle("sd.ui.tab.notes"), showNotes::run);
        }).row();

        cont.add(content).grow().row();

        showCalc.run();
        addCloseButton();
    }

    private void buildCalcPage(Table t) {
        Table calc = new Table();

        displayLabel = new Label("0");
        displayLabel.setAlignment(Align.right);
        calc.add(displayLabel).colspan(4).growX().pad(8f).height(50f).row();
        calc.image().color(Color.gray).colspan(4).height(1f).growX().pad(0f, 4f, 8f, 4f).row();

        String[][] rows = {
            {"7", "8", "9", "/"},
            {"4", "5", "6", "*"},
            {"1", "2", "3", "-"},
            {"0", ".", "=", "+"},
            {"C", "<-", "(", ")"},
        };

        for (String[] row : rows) {
            for (String lbl : row) {
                String display = lbl.equals("=") ? "[cyan]=" : (lbl.equals("C") ? "[red]C" : lbl);
                calc.button(display, () -> onCalcButton(lbl)).size(72f, 56f).pad(3f);
            }
            calc.row();
        }

        t.add(calc).center().pad(10f);
    }

    private void onCalcButton(String btn) {
        switch (btn) {
            case "C" -> {
                expression.setLength(0);
                displayLabel.setText("0");
                justComputed = false;
            }
            case "<-" -> {
                if (expression.length() > 0)
                    expression.deleteCharAt(expression.length() - 1);
                displayLabel.setText(expression.length() == 0 ? "0" : expression.toString());
                justComputed = false;
            }
            case "=" -> {
                try {
                    double result = new ExprParser().parse(expression.toString());
                    String res = (result == Math.floor(result) && !Double.isInfinite(result))
                        ? String.valueOf((long) result)
                        : String.format("%.8f", result)
                            .replaceAll("0+$", "")
                            .replaceAll("\\.$", "");
                    displayLabel.setText(res);
                    expression.setLength(0);
                    expression.append(res);
                    justComputed = true;
                } catch (Exception e) {
                    displayLabel.setText(bundle("sd.ui.calc.error"));
                    expression.setLength(0);
                    justComputed = false;
                }
            }
            default -> {
                if (justComputed && btn.matches("[0-9.]")) expression.setLength(0);
                justComputed = false;
                expression.append(btn);
                displayLabel.setText(expression.toString());
            }
        }
    }

    private void buildNotesPage(Table t) {
        ScrollPane pane = new ScrollPane(new Table(inner -> {
            inner.top().left().defaults().growX().pad(4f);

            inner.add("[accent]" + bundle("sd.ui.notes.builtin")).left().padTop(8f).row();

            for (int i = 1; i <= BUILTIN_NOTE_COUNT; i++) {
                String title = bundle("sd.note." + i + ".title");
                String body  = bundle("sd.note." + i + ".body");
                inner.table(card -> {
                    card.left().margin(8f);
                    card.add("[cyan]" + title).left().row();
                    card.add(body).color(Color.lightGray).left().wrap().width(360f).row();
                }).fillX().pad(3f).row();
                inner.image().color(Color.darkGray).height(1f).growX().row();
            }

            inner.add("[accent]" + bundle("sd.ui.notes.custom")).left().padTop(12f).row();

            Table customList = new Table();
            refreshCustomNotes(customList);
            inner.add(customList).row();

            TextField input = new TextField();
            input.setMessageText(bundle("sd.ui.notes.placeholder"));
            inner.add(input).growX().pad(4f).row();

            inner.button("[green]" + bundle("sd.ui.notes.add"), () -> {
                String text = input.getText().trim();
                if (!text.isEmpty()) {
                    Seq<String> notes = loadNotes();
                    notes.add(text);
                    saveNotes(notes);
                    input.clearText();
                    refreshCustomNotes(customList);
                }
            }).growX().height(38f).pad(4f).row();

        }), Styles.defaultPane);

        t.add(pane).grow();
    }

    private void refreshCustomNotes(Table list) {
        list.clear();
        Seq<String> notes = loadNotes();
        if (notes.isEmpty()) {
            list.add("[gray]" + bundle("sd.ui.notes.empty")).left().pad(4f).row();
            return;
        }
        for (int i = 0; i < notes.size; i++) {
            int fi = i;
            String text = notes.get(i);
            list.table(row -> {
                row.add("\u2022 " + text).growX().left().wrap().width(330f).pad(4f);
                row.button("[red]\u2715", () -> {
                    Seq<String> n = loadNotes();
                    n.remove(fi);
                    saveNotes(n);
                    refreshCustomNotes(list);
                }).size(38f, 32f).pad(2f);
            }).growX().pad(2f).row();
        }
    }

    private Seq<String> loadNotes() {
        String raw = Core.settings.getString("spacedustry-notes", "");
        if (raw.isEmpty()) return new Seq<>();
        Seq<String> result = new Seq<>();
        for (String s : raw.split("\u0001")) {
            if (!s.isEmpty()) result.add(s);
        }
        return result;
    }

    private void saveNotes(Seq<String> notes) {
        Core.settings.put("spacedustry-notes", String.join("\u0001", notes.list()));
    }

    private static String bundle(String key) {
        return Core.bundle.get(key, key);
    }

    static class ExprParser {
        private String s;
        private int pos;

        double parse(String expr) {
            s = expr.replaceAll("\\s+", "");
            pos = 0;
            double result = parseExpr();
            if (pos != s.length()) throw new RuntimeException("Unexpected char at " + pos);
            return result;
        }

        private double parseExpr() {
            double v = parseTerm();
            while (pos < s.length() && (s.charAt(pos) == '+' || s.charAt(pos) == '-')) {
                char op = s.charAt(pos++);
                v = (op == '+') ? v + parseTerm() : v - parseTerm();
            }
            return v;
        }

        private double parseTerm() {
            double v = parseFactor();
            while (pos < s.length() && (s.charAt(pos) == '*' || s.charAt(pos) == '/')) {
                char op = s.charAt(pos++);
                double f = parseFactor();
                if (op == '/' && f == 0) throw new ArithmeticException("Division by zero");
                v = (op == '*') ? v * f : v / f;
            }
            return v;
        }

        private double parseFactor() {
            if (pos < s.length() && s.charAt(pos) == '-') { pos++; return -parseFactor(); }
            if (pos < s.length() && s.charAt(pos) == '(') {
                pos++;
                double v = parseExpr();
                if (pos >= s.length() || s.charAt(pos) != ')')
                    throw new RuntimeException("Missing ')'");
                pos++;
                return v;
            }
            int start = pos;
            while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.'))
                pos++;
            if (pos == start) throw new RuntimeException("Expected number at pos " + pos);
            return Double.parseDouble(s.substring(start, pos));
        }
    }
}
