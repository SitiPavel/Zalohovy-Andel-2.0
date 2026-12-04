package cz.sitina.bakalarskaprace.zalohovyandel.services.TableServices;

import cz.sitina.bakalarskaprace.zalohovyandel.models.ComparedItemOperItemRowModel;
import cz.sitina.bakalarskaprace.zalohovyandel.models.datPacks.BlockedFileTreeRow;
import cz.sitina.bakalarskaprace.zalohovyandel.models.enums.CompareOperations;
import cz.sitina.bakalarskaprace.zalohovyandel.models.taskType.TaskModel;
import cz.sitina.bakalarskaprace.zalohovyandel.services.popupSevice.TreeTableContextMenuService;
import cz.sitina.bakalarskaprace.zalohovyandel.services.utilities.IconManagerUtility;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.List;
import java.util.function.Supplier;

public class TreeTableGuiModify {
    private final IconManagerUtility iconManager = new IconManagerUtility();
    private final TreeTableContextMenuService treeTableContextMenuService = new TreeTableContextMenuService();


    private static final List<String> listOfRowStyle = List.of(
            "row-equals", "row-ignore", "row-delete",
            "row-update", "row-add", "row-uknow", "row-FOLDER_UNEVEN",
            "row-FOLDER_DELETE","row-FOLDER_UPDATE","row-FOLDER_ADD",
            "row-FOLDER_UNKNOWN","row-FOLDER_IGNORE"
    );


    /**
     * PRO JEDNOTLIVÉ řádky
     *  metoda - setRowFactory
     * */

    // Zpětně kompatibilní metoda s 1 parametrem
    public void rowFormatingByOperation(TreeTableView<ComparedItemOperItemRowModel> treeTable) {
        rowFormatingByOperation(treeTable, null, null, null, null, null, null, null, null, null, null);
    }

    // Zpětně kompatibilní metoda s parametry sloupců
    public void rowFormatingByOperation(TreeTableView<ComparedItemOperItemRowModel> treeTable,
                                        TreeTableColumn<?, ?> leftColName,
                                        TreeTableColumn<?, ?> leftColSize,
                                        TreeTableColumn<?, ?> leftColLastModify,
                                        TreeTableColumn<?, ?> operationCol,
                                        TreeTableColumn<?, ?> rightColName,
                                        TreeTableColumn<?, ?> rightColSize,
                                        TreeTableColumn<?, ?> rightColLastModify) {
        rowFormatingByOperation(treeTable,
                leftColName, leftColSize, leftColLastModify,
                operationCol,
                rightColName, rightColSize, rightColLastModify,
                null, null, null);
    }

    /// nastaví barvu řádku podle operace a přidá obsluhu kontextového menu včetně tasku pro blokování
    public void rowFormatingByOperation(TreeTableView<ComparedItemOperItemRowModel> treeTable,
                                        TreeTableColumn<?, ?> leftColName,
                                        TreeTableColumn<?, ?> leftColSize,
                                        TreeTableColumn<?, ?> leftColLastModify,
                                        TreeTableColumn<?, ?> operationCol,
                                        TreeTableColumn<?, ?> rightColName,
                                        TreeTableColumn<?, ?> rightColSize,
                                        TreeTableColumn<?, ?> rightColLastModify,
                                        Supplier<TaskModel> taskSupplier,
                                        Runnable onBlockChanged,
                                        Runnable refreshStatistics) {

        treeTable.setRowFactory(tv -> {
            TreeTableRow<ComparedItemOperItemRowModel> row = new TreeTableRow<ComparedItemOperItemRowModel>() {
                @Override
                protected void updateItem(ComparedItemOperItemRowModel item, boolean empty) {
                    super.updateItem(item, empty);

                    // 1. ZÁSADNÍ KROK: Než cokoliv uděláme, vymažeme VŠECHNY naše vlastní třídy.
                    // Tím zajistíme, že zrecyklovaný řádek je úplně čistý.
                    getStyleClass().removeAll(listOfRowStyle);

                    // 2. Ošetření prázdného řádku nebo složky
                    if (item == null || empty || item.getOperation() == null) {
                        return; // Řádek je teď čistý a prázdný, končíme.
                    }

                    // 3. Přidání správné třídy podle operace
                    switch (item.getOperation()) {
                        case EQUALS -> getStyleClass().add("row-equals");
                        case IGNORE -> getStyleClass().add("row-ignore");
                        case DELETE_LEFT, DELETE_RIGHT, DELETE_BOTH -> getStyleClass().add("row-delete");
                        case UPDATE_LEFT, UPDATE_RIGHT -> getStyleClass().add("row-update");
                        case ADD_LEFT, ADD_RIGHT -> getStyleClass().add("row-add");
                        case UNKNOWN -> getStyleClass().add("row-uknow");

                        case FOLDER_UNEVEN -> getStyleClass().add("row-FOLDER_UNEVEN");
                        case FOLDER_DELETE_LEFT, FOLDER_DELETE_RIGHT, FOLDER_DELETE_BOTH ->
                                getStyleClass().add("row-FOLDER_DELETE");
                        case FOLDER_UPDATE_LEFT, FOLDER_UPDATE_RIGHT -> getStyleClass().add("row-FOLDER_UPDATE");
                        case FOLDER_ADD_LEFT, FOLDER_ADD_RIGHT -> getStyleClass().add("row-FOLDER_ADD");
                        case FOLDER_UNKNOWN -> getStyleClass().add("row-FOLDER_UNKNOWN");
                        case FOLDER_IGNORE -> getStyleClass().add("row-FOLDER_IGNORE");
                    }
                }

            };

            // OPRAVENO: Napojení kontextového menu na řádek TreeTableView s předáním taskSupplieru
            row.setOnContextMenuRequested(event -> {
                treeTableContextMenuService.handleContextMenu(event, row, treeTable,
                        leftColName, leftColSize, leftColLastModify,
                        operationCol,
                        rightColName, rightColSize, rightColLastModify,
                        taskSupplier,
                        onBlockChanged,
                        refreshStatistics);
            });

            return row;
        });
    }

    /**
     * PRO JEDNOTLIVÉ BUŇKY
     * metoda - setCellFactory
     * */

    /// nastaví objekt pro ikonu
    public ImageView findAndSetForOperationIcon(TreeTableCell<?,?> cell) {
        ImageView imageView = new ImageView();
        //Inicializační blok, spustí se pouze jednou

        cell.getStyleClass().add("operationCell");
            // zachování poměrů a vyhlazení při změně velikosti
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        // vycentrování
        cell.setAlignment(javafx.geometry.Pos.CENTER);
        cell.setStyle("-fx-padding: 0px;");
        // outomatická velikost podle šířky sloupce a řádků
        imageView.fitWidthProperty().bind(cell.widthProperty());
        imageView.fitHeightProperty().bind(cell.heightProperty());

        return imageView;
    }



    ///  vrátí správnou ikonu operace
    public Image getIconForOperation(CompareOperations operation) {
        switch (operation) {
            case EQUALS ->      {return  iconManager.getIconEquals();}
            case IGNORE ->      {return  iconManager.getIconIgnore();}
            case DELETE_LEFT -> {return  iconManager.getIconDeleteLeft();}
            case DELETE_RIGHT ->{return  iconManager.getIconDeleteRight();}
            case DELETE_BOTH -> {return  iconManager.getIconDeleteBoth();}
            case UPDATE_LEFT -> {return  iconManager.getIconUpdateLeft();}
            case UPDATE_RIGHT ->{return  iconManager.getIconUpdateRight();}
            case ADD_LEFT ->    {return  iconManager.getIconAddLeft();}
            case ADD_RIGHT ->   {return  iconManager.getIconAddRight();}
            case UNKNOWN ->     {return  iconManager.getIconUnknown();}
            case FOLDER ->      {return  iconManager.getIconFolder();}
            case FOLDER_UNEVEN ->       {return  iconManager.getIconFOLDER_UNEVEN();}
            case FOLDER_EQUALS ->       {return  iconManager.getIconFOLDER_EQUALS();}
            case FOLDER_DELETE_LEFT ->  {return  iconManager.getIconFOLDER_DELETE_LEFT();}
            case FOLDER_DELETE_RIGHT -> {return  iconManager.getIconFOLDER_DELETE_RIGHT();}
            case FOLDER_DELETE_BOTH ->  {return  iconManager.getIconFOLDER_DELETE_BOTH();}
            case FOLDER_UPDATE_LEFT ->  {return  iconManager.getIconFOLDER_UPDATE_LEFT();}
            case FOLDER_UPDATE_RIGHT -> {return  iconManager.getIconFOLDER_UPDATE_RIGHT();}
            case FOLDER_ADD_LEFT ->     {return  iconManager.getIconFOLDER_ADD_LEFT();}
            case FOLDER_ADD_RIGHT ->    {return  iconManager.getIconFOLDER_ADD_RIGHT();}
            case FOLDER_UNKNOWN ->      {return  iconManager.getIconFOLDER_UNKNOWN();}
            case FOLDER_IGNORE ->       {return  iconManager.getIconFOLDER_IGNORE();}
        }
        return null;
    }

    /// OPRAVENO: Vrátí velkou ikonu operace (*_lrg.png) pro operace souborů a standardní pro složky
    public Image getLargeIconForOperation(CompareOperations operation) {
        if (operation == null) {
            return null;
        }
        switch (operation) {
            case EQUALS ->      {return iconManager.getIconEquals_lrg();}
            case IGNORE ->      {return iconManager.getIconIgnore_lrg();}
            case DELETE_LEFT -> {return iconManager.getIconDeleteLeft_lrg();}
            case DELETE_RIGHT ->{return iconManager.getIconDeleteRight_lrg();}
            case DELETE_BOTH -> {return iconManager.getIconDeleteBoth_lrg();}
            case UPDATE_LEFT -> {return iconManager.getIconUpdateLeft_lrg();}
            case UPDATE_RIGHT ->{return iconManager.getIconUpdateRight_lrg();}
            case ADD_LEFT ->    {return iconManager.getIconAddLeft_lrg();}
            case ADD_RIGHT ->   {return iconManager.getIconAddRight_lrg();}
            case UNKNOWN ->     {return iconManager.getIconUnknown_lrg();}
            default ->          {return getIconForOperation(operation);}
        }
    }



    /// --- Výpočet odsazení (Indentation) ---
    // Získáme index buňky
    public void setIndentByDeepForCell(int index, TreeTableView<?> treeTableView, TreeTableCell<?, ?> cell) {
        int currentIndex = index;

        // Ochrana indexu
        if (currentIndex >= 0 && currentIndex < treeTableView.getExpandedItemCount()) {
            TreeItem<ComparedItemOperItemRowModel> curentTreeItem =
                    (TreeItem<ComparedItemOperItemRowModel>) treeTableView.getTreeItem(currentIndex);

            if (curentTreeItem != null) {
                int level = treeTableView.getTreeItemLevel(curentTreeItem);

                // Pokud má root skrytý, první viditelné položky jsou level 1.
                // Pokud chceš level 1 bez odsazení, použij (level - 1).
                // Pokud chceš odsazení už od začátku, nechej jen (level).
                double indentPerLevel = 15;

                // Math.max zajistí, že nepůjdeme do mínusu
                double indent = Math.max(0, (level - 1) * indentPerLevel);

                // Nastavíme padding
                cell.setPadding(new Insets(2, 2, 2, indent));
            }
        }
    }

    ///  vrací ikonu podle formátu souboru (zatím formáty neodlišujeme)
    public ImageView getIconByRowFormat(CompareOperations operation) {
        ImageView imageView = new ImageView();
        {
            imageView.setFitWidth(16);
            imageView.setFitHeight(16);
            imageView.setPreserveRatio(true);
        }

        if (operation.toString().contains("FOLDER")) {
            imageView.setImage(iconManager.getFolder20x20());
        } else {
            imageView.setImage(iconManager.getFile20x20());
        }

        return imageView;

    }

    public ImageView getIconByIsFolder(boolean isFolder) {
        ImageView imageView = new ImageView();
        {
            imageView.setFitWidth(16);
            imageView.setFitHeight(16);
            imageView.setPreserveRatio(true);
        }

        if (isFolder) {
            imageView.setImage(iconManager.getFolder20x20());
        } else {
            imageView.setImage(iconManager.getFile20x20());
        }

        return imageView;

    }

    private static final String MIN_THUMB_ATTACHED_KEY = "zalohovyAndel.minScrollBarThumbAttached";

    /**
     * Programově zajistí minimální výšku jezdce (thumb) vertikálního posuvníku pro scrollovatelné komponenty
     * (TreeTableView, TableView, ListView, TreeView, ScrollPane).
     * Řeší chování JavaFX ScrollBarSkin, který při tisících řádků zmenší jezdec pod viditelnou mez
     * a ignoruje CSS pravidlo -fx-min-height na .thumb.
     *
     * @param scrollableControl cílová scrollovatelná komponenta (např. TreeTableView)
     * @param minThumbHeightPx  minimální garantovaná výška jezdce v pixelech (např. 24.0)
     */
    public void enforceMinScrollBarThumbSize(Control scrollableControl, double minThumbHeightPx) {
        if (scrollableControl == null || minThumbHeightPx <= 0) {
            return;
        }

        Runnable tryAttach = () -> attachMinThumbToVerticalScrollBar(scrollableControl, minThumbHeightPx);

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

    public CheckBox getCheckBox(boolean isSelected) {
        CheckBox checkBox = new CheckBox();
        {
            checkBox.setSelected(isSelected);
            checkBox.getStyleClass().addAll("checkBox_styl2", "modify_opacity1");
            checkBox.setDisable(true);
        }
        return checkBox;
    }
}
