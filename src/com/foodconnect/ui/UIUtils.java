/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.ui;

/**
 *
 * @author A S P I R E 3
 */

import java.awt.Color;
import java.awt.Component;
import java.awt.Font; // <--- THIS WAS MISSING
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;

public class UIUtils {
    public static class RoundedBorder implements Border {

        private int radius;
        private Color color;
        private int thickness;

        public RoundedBorder(int radius, Color color, int thickness) {
            this.radius = radius;
            this.color = color;
            this.thickness = thickness;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.drawRoundRect(x + thickness / 2, y + thickness / 2, width - thickness, height - thickness, radius, radius);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(8, 12, 8, 12);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    public static void styleTextField(JTextComponent field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(Color.BLACK);
        field.setCaretColor(new Color(46, 125, 50));

        Border defaultBorder = new RoundedBorder(10, new Color(200, 200, 200), 1);
        field.setBorder(defaultBorder);
        field.setOpaque(false);

        Border focusBorder = new RoundedBorder(10, new Color(46, 125, 50), 2);

        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(focusBorder);
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(defaultBorder);
            }
        });
    }

    public static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(new RoundedBorder(15, bg, 0));
        btn.setOpaque(true);

        Color originalBg = bg;
        Color hoverBg = bg.darker();

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hoverBg);
                btn.setBorder(new RoundedBorder(15, hoverBg, 0));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(originalBg);
                btn.setBorder(new RoundedBorder(15, originalBg, 0));
            }

            @Override
            public void mousePressed(MouseEvent e) {
                btn.setBackground(originalBg.brighter());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                btn.setBackground(hoverBg);
            }
        });
    }
}