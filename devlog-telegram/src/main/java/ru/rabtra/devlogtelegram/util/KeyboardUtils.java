package ru.rabtra.devlogtelegram.util;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

import java.util.ArrayList;
import java.util.List;

public final class KeyboardUtils {

    private KeyboardUtils() {}

    public static InlineKeyboardMarkup createKeyboard(List<InlineKeyboardButton> buttons, int buttonsPerRow) {
        if (buttons == null || buttons.isEmpty()) {
            return new InlineKeyboardMarkup(new ArrayList<>());
        }
        List<InlineKeyboardRow> rows = new ArrayList<>();
        InlineKeyboardRow currRow = new InlineKeyboardRow();
        for (int i = 0; i < buttons.size(); i++) {
            currRow.add(buttons.get(i));
            if ((i + 1) % buttonsPerRow == 0 || i == buttons.size() - 1) {
                rows.add(currRow);
                currRow = new InlineKeyboardRow();
            }
        }
        return new InlineKeyboardMarkup(rows);
    }
}
