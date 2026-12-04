package cz.sitina.bakalarskaprace.zalohovyandel.services.utilities;

import cz.sitina.bakalarskaprace.zalohovyandel.models.enums.CompareStrategy;
import cz.sitina.bakalarskaprace.zalohovyandel.models.enums.FinishProcesStatus;
import javafx.application.Platform;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.Image;

public  class GuiUtility {

    private static IconManagerUtility iconManager = new IconManagerUtility();

    public static Image findIconForStrategy(CompareStrategy strategy) {
        return  switch (strategy) {
            case BIDIRECTIONAL_SYNC -> iconManager.getBiDirectionalSync();
            case BACKUP_TO_RIGHT -> iconManager.getOneWayLeftToRight();
            case BACKUP_TO_LEFT -> iconManager.getOneWayRightToLeft();
            case MIRRORING_to_RIGHT -> iconManager.getMirroringLeftToRight();
            case MIRRORING_TO_lEFT -> iconManager.getMirroringRightToLeft();
        };
    }

    public static Image getIconProcessStatus(FinishProcesStatus status) {
        return switch (status) {
            case SUCCESS -> iconManager.getCheckMark();
            case FAILURE -> iconManager.getError();
            case INTERRUPTED -> iconManager.getCros();
        };
    }

    public static Image getIconBackupWork(boolean isRecovery) {
        if (isRecovery) {
            return iconManager.getRecoveryWork();
        }
        return iconManager.getBackupWork();
    }

    // omezení a pořítání znaků v polích
    public static void setupCharacterLimit(TextInputControl inputField, Label countLabel, int maxChars) {

        // 1. Zabezpečení vstupu (TextFormatter)
        // Zabrání vložení textu, pokud by nová délka přesáhla maximum. Mazání vždy projde.
        inputField.setTextFormatter(new TextFormatter<>(change -> {
            if (change.getControlNewText().length() <= maxChars) {
                return change;
            }
            return null; // Odmítnutí změny
        }));

        // 2. Vizuální odezva a počítadlo (Listener)
        inputField.textProperty().addListener((observable, oldValue, newValue) -> {
            int currentLength = newValue.length();

            // Aktualizace textu v Labelu
            countLabel.setText(currentLength + " / " + maxChars);

            // Změna barvy rámečku
            if (currentLength >= maxChars) {
                // Přidáme červený rámeček přímo přes styl
                inputField.setStyle("-fx-border-color: -fx-color-mark2; -fx-border-width: 2px;");
                countLabel.setStyle("-fx-text-fill: -fx-color-mark2;"); // Volitelně zčervená i samotné počítadlo
            } else {
                // Vrátíme do původního stavu
                inputField.setStyle("");
                countLabel.setStyle("");
            }
        });

        // 3. Počáteční nastavení při spuštění okna (aby na začátku nebyl Label prázdný)
        countLabel.setText(inputField.getText().length() + " / " + maxChars);
    }

    // OPRAVENO: Centralizace garance minimální výšky jezdce vertikálního posuvníku pro všechny scrollovatelné komponenty
    private static final String MIN_THUMB_ATTACHED_KEY = "zalohovyAndel.minScrollBarThumbAttached";

    /**
     * Programově zajistí výchozí minimální výšku jezdce (thumb) vertikálního posuvníku ({@link Constants#MIN_SCROLLBAR_THUMB_HEIGHT})
     * pro libovolnou scrollovatelnou komponentu (TreeTableView, TableView, ListView, TreeView, ScrollPane, TextArea).
     */
    public static void enforceMinScrollBarThumbSize(Control scrollableControl) {
        enforceMinScrollBarThumbSize(scrollableControl, Constants.MIN_SCROLLBAR_THUMB_HEIGHT);
    }

    /**
     * Programově zajistí minimální výšku jezdce (thumb) vertikálního posuvníku.
     * Řeší chování JavaFX ScrollBarSkin, který při velkém objemu dat zmenší jezdec pod viditelnou mez
     * a ignoruje CSS pravidlo -fx-min-height na .thumb.
     *
     * @param scrollableControl cílová scrollovatelná komponenta
     * @param minThumbHeightPx  minimální garantovaná výška jezdce v pixelech
     */
    public static void enforceMinScrollBarThumbSize(Control scrollableControl, double minThumbHeightPx) {
        if (scrollableControl == null || minThumbHeightPx <= 0) {
            return;
        }

        Runnable tryAttach = () -> {
            attachMinThumbToVerticalScrollBar(scrollableControl, minThumbHeightPx);
            // OPRAVENO: Podpora pro TextArea, která má posuvník uvnitř vnořeného ScrollPane
            if (scrollableControl instanceof TextArea) {
                Node innerScrollPane = scrollableControl.lookup(".scroll-pane");
                if (innerScrollPane instanceof ScrollPane sp
                        && !Boolean.TRUE.equals(sp.getProperties().get(MIN_THUMB_ATTACHED_KEY))) {
                    sp.getProperties().put(MIN_THUMB_ATTACHED_KEY, Boolean.TRUE);
                    enforceMinScrollBarThumbSize(sp, minThumbHeightPx);
                }
            }
        };

        if (scrollableControl.getSkin() != null) {
            Platform.runLater(tryAttach);
        }

        scrollableControl.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                Platform.runLater(tryAttach);
            }
        });

        scrollableControl.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(tryAttach);
            }
        });
    }

    private static void attachMinThumbToVerticalScrollBar(Control scrollableControl, double minThumbHeightPx) {
        for (Node node : scrollableControl.lookupAll(".scroll-bar")) {
            if (node instanceof ScrollBar scrollBar && scrollBar.getOrientation() == Orientation.VERTICAL) {
                if (Boolean.TRUE.equals(scrollBar.getProperties().get(MIN_THUMB_ATTACHED_KEY))) {
                    continue;
                }
                scrollBar.getProperties().put(MIN_THUMB_ATTACHED_KEY, Boolean.TRUE);

                final boolean[] adjusting = {false};
                Runnable enforceMinVisibleAmount = () -> {
                    if (adjusting[0] || !scrollBar.isVisible()) {
                        return;
                    }
                    double trackHeight = scrollBar.getHeight();
                    if (trackHeight <= minThumbHeightPx) {
                        return;
                    }
                    double range = scrollBar.getMax() - scrollBar.getMin();
                    if (range <= 0) {
                        return;
                    }
                    // Dolní mez visibleAmount tak, aby ScrollBarSkin vykreslil jezdec alespoň o výšce minThumbHeightPx
                    // Horní strop 50 % dráhy zabrání stavu thumbLength == trackLength, který by zablokoval tažení
                    double minVisibleAmount = Math.min(range * 0.5, range * (minThumbHeightPx / trackHeight));
                    if (scrollBar.getVisibleAmount() < minVisibleAmount) {
                        adjusting[0] = true;
                        try {
                            scrollBar.setVisibleAmount(minVisibleAmount);
                        } finally {
                            adjusting[0] = false;
                        }
                    }
                };

                scrollBar.visibleAmountProperty().addListener((obs, oldVal, newVal) -> enforceMinVisibleAmount.run());
                scrollBar.heightProperty().addListener((obs, oldVal, newVal) -> enforceMinVisibleAmount.run());
                scrollBar.maxProperty().addListener((obs, oldVal, newVal) -> enforceMinVisibleAmount.run());
                scrollBar.minProperty().addListener((obs, oldVal, newVal) -> enforceMinVisibleAmount.run());
                scrollBar.visibleProperty().addListener((obs, oldVal, newVal) -> {
                    if (Boolean.TRUE.equals(newVal)) {
                        enforceMinVisibleAmount.run();
                    }
                });

                enforceMinVisibleAmount.run();
            }
        }
    }

}
