package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Tasks;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;

import java.awt.Desktop;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;

final class ScreenshotsPage implements MenuPage {
    private static final int COLUMNS = 3;
    private static final float GAP = 8;

    private static final class ImageTransfer implements Transferable {
        private final Image image;

        ImageTransfer(Image image) { this.image = image; }

        @Override public DataFlavor[] getTransferDataFlavors() { return new DataFlavor[] {DataFlavor.imageFlavor}; }
        @Override public boolean isDataFlavorSupported(DataFlavor flavor) { return DataFlavor.imageFlavor.equals(flavor); }
        @Override public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!isDataFlavorSupported(flavor)) throw new UnsupportedFlavorException(flavor);
            return image;
        }
    }

    private interface FileAction {
        void run() throws IOException;
    }

    private final ScreenshotManager module;
    private final Thumbnails thumbnails = new Thumbnails();
    private List<File> files = Collections.emptyList();
    /** File whose delete button was pressed once. */
    private File confirming;

    ScreenshotsPage(ScreenshotManager module) { this.module = module; }

    @Override public String title() { return "Screenshots"; }
    @Override public String icon() { return "images"; }
    @Override public boolean isAvailable() { return module.isEnabled(); }

    private static File folder() { return new File(Minecraft.getInstance().gameDirectory, "screenshots"); }

    @Override public void onOpen() { refresh(); }

    @Override public void onClose() {
        thumbnails.close();
        confirming = null;
    }

    private void refresh() {
        Tasks.io().execute(() -> {
            File[] found = folder().listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".png"));
            File[] sorted = found == null ? new File[0] : found;
            Arrays.sort(sorted, Comparator.comparingLong(File::lastModified).reversed());
            Tasks.onMainThread(() -> files = Arrays.asList(sorted));
        });
    }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        Fonts.BOLD.draw("Screenshots", x, y, 13, Theme.TEXT);
        Fonts.REGULAR.draw(files.size() + (files.size() == 1 ? " picture" : " pictures"), x, y + 18, 7, Theme.TEXT_FAINT);
        if (ui.button("shots.folder", "Open folder", "folder-open", x + w - 86, y, 86, 20, Ui.Style.SECONDARY)) {
            inBackground("Could not open the folder", () -> {
                Files.createDirectories(folder().toPath());
                Desktop.getDesktop().open(folder());
            });
        }
        float top = y + 34;
        float height = h - 34;
        float start = ui.beginScroll("shots", x, top, w, height);
        if (files.isEmpty()) Fonts.MEDIUM.drawCentered("Press F2 in game to take a screenshot", x + w / 2, top + height / 2 - 8, 9, Theme.TEXT_FAINT);
        float cell = (w - 7 - GAP * (COLUMNS - 1)) / COLUMNS;
        float picture = cell * 9 / 16;
        float rowHeight = picture + 30 + GAP;
        for (int i = 0; i < files.size(); i++) {
            float cy = start + i / COLUMNS * rowHeight;
            if (cy + rowHeight < top || cy > top + height) continue;
            card(ui, files.get(i), x + i % COLUMNS * (cell + GAP), cy, cell, picture);
        }
        int rows = (files.size() + COLUMNS - 1) / COLUMNS;
        ui.endScroll("shots", x, top, w, height, rows * rowHeight);
    }

    private void card(Ui ui, File file, float x, float y, float w, float picture) {
        String id = "shot." + file.getName();
        boolean hover = ui.hovered(x, y, w, picture);
        Render2D.rounded(x, y, w, picture + 30, 6, 0xFF15151D);
        AbstractTexture texture = thumbnails.texture(file);
        if (texture == null) {
            Fonts.icon("image", x + w / 2 - 7, y + picture / 2 - 7, 14, Theme.TEXT_FAINT);
        } else {
            float aspect = thumbnails.aspect(file);
            float iw = Math.min(w, picture * aspect);
            float ih = iw / aspect;
            Render2D.image(texture, x + (w - iw) / 2, y + (picture - ih) / 2, iw, ih, hover ? 1 : 0.88f);
        }
        if (hover) {
            Render2D.outline(x, y, w, picture, 3, 1, Colors.withAlpha(Theme.primary(), 0xC0));
            ui.tooltip("Open");
        }
        if (ui.clicked(x, y, w, picture)) inBackground("Could not open the picture", () -> Desktop.getDesktop().open(file));
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(file.getName().replace(".png", ""), 6.5f, w - 12), x + 6, y + picture + 3, 6.5f, Theme.TEXT_MUTED);
        if (ui.iconButton(id + ".copy", "copy", "Copy picture", x + 4, y + picture + 13, 15, Theme.TEXT_MUTED)) copy(file);
        if (!file.equals(confirming)) {
            if (ui.iconButton(id + ".delete", "trash-2", "Delete", x + w - 19, y + picture + 13, 15, Theme.DANGER)) confirming = file;
            return;
        }
        if (ui.button(id + ".no", "Keep", null, x + w - 78, y + picture + 13, 32, 14, Ui.Style.GHOST)) confirming = null;
        else if (ui.button(id + ".yes", "Delete", null, x + w - 44, y + picture + 13, 40, 14, Ui.Style.DANGER)) delete(file);
    }

    private void copy(File file) {
        inBackground("Could not copy the picture", () -> {
            Image image = ImageIO.read(file);
            if (image == null) throw new IOException("not an image");
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new ImageTransfer(image), null);
            PulseClient.notifications().success("Picture copied", file.getName());
        });
    }

    private void delete(File file) {
        confirming = null;
        thumbnails.remove(file);
        inBackground("Could not delete the picture", () -> {
            Files.deleteIfExists(file.toPath());
            refresh();
        });
    }

    private static void inBackground(String failure, FileAction action) {
        Tasks.io().execute(() -> {
            try {
                action.run();
            } catch (IOException | RuntimeException e) {
                PulseClient.notifications().error(failure, String.valueOf(e.getMessage()));
            }
        });
    }
}
