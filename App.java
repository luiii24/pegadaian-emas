package com.mycompany.mavenproject2;

import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Kelas utama JavaFX untuk Sistem Pegadaian Digital.
 * Menyediakan dua tab utama: Data Nasabah dan Log Transaksi, serta jendela detail
 * transaksi per nasabah yang mendukung jaminan Emas, Elektronik (HP/Laptop), dan BPKB.
 */
public class App extends Application {

    private final Pegadaian pegadaian = new Pegadaian();

    private final ObservableList<Nasabah> dbNasabahList = FXCollections.observableArrayList();
    private final ObservableList<TransaksiGadai> dbTransaksiList = FXCollections.observableArrayList();
    private final ObservableList<LogTransaksi> dbLogList = FXCollections.observableArrayList();

    private TableView<Nasabah> tableNasabah;
    private final DatePicker dpSimulasi = new DatePicker(LocalDate.now());

    private final NumberFormat rpFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private final DateTimeFormatter df = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private final DateTimeFormatter dtfCetak = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");

    private static final String HIJAU = "#15803d";
    private static final String BIRU = "#2563eb";
    private static final String MERAH = "#dc2626";
    private static final String ORANYE = "#f59e0b";

    // ------------------------------------------------------------------ LOG

    /**
     * Mencatat satu aktivitas ke log. Catatan terbaru selalu berada di baris paling atas.
     */
    private void catat(LogTransaksi.Aksi aksi, String idTrx, Nasabah n, double nominal, String ket) {
        dbLogList.add(0, new LogTransaksi(aksi, idTrx, n, nominal, ket));
    }

    private String statusTrx(TransaksiGadai trx) {
        if (trx.isLunas()) return "LUNAS";
        if (trx.isMenunggak(dpSimulasi.getValue())) return "MENUNGGAK";
        return "AKTIF";
    }

    private static String warnaStatus(String s) {
        switch (s) {
            case "LUNAS": case "Pelunasan": return "#16a34a";
            case "MENUNGGAK": case "Ditolak": return MERAH;
            case "AKTIF": case "Bayar Angsuran": return BIRU;
            case "Gadai Baru": return "#b45309";
            default: return "#475569";
        }
    }

    /** Sel tabel berteks tebal yang warnanya mengikuti nilai teksnya. */
    private <T> TableCell<T, String> selBerwarna(Function<String, String> warna) {
        return new TableCell<T, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else { setText(item); setStyle("-fx-text-fill: " + warna.apply(item) + "; -fx-font-weight: bold;"); }
            }
        };
    }

    // ------------------------------------------------------------------ MAIN WINDOW

    @Override
    public void start(Stage primaryStage) {

        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setStyle("-fx-background-color: " + HIJAU + ";");
        topBar.setAlignment(Pos.CENTER_LEFT);

        VBox judulBox = new VBox(2);
        Label lblTitle = new Label("Sistem Pegadaian Digital");
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        lblTitle.setTextFill(Color.WHITE);
        Label lblSub = new Label("Gadai Emas  •  Elektronik (HP & Laptop)  •  BPKB");
        lblSub.setTextFill(Color.web("#dcfce7"));
        judulBox.getChildren().addAll(lblTitle, lblSub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblSimulasi = new Label("Tanggal Sistem (Simulasi):");
        lblSimulasi.setTextFill(Color.WHITE);
        lblSimulasi.setStyle("-fx-font-weight: bold;");
        dpSimulasi.setPrefWidth(130);
        dpSimulasi.valueProperty().addListener((o, a, b) -> tableNasabah.refresh());

        topBar.getChildren().addAll(judulBox, spacer, lblSimulasi, dpSimulasi);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        Tab tabNasabah = new Tab("👥  Data Nasabah", buatPanelNasabah(primaryStage));
        Tab tabLog = new Tab("📋  Log Transaksi", buatPanelLog());
        tabs.getTabs().addAll(tabNasabah, tabLog);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabs);

        Scene scene = new Scene(root, 1100, 650);
        primaryStage.setTitle("Sistem Pegadaian Digital (JavaFX)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /** Membangun tab daftar nasabah: pencarian, tombol tambah, dan tabel. */
    private VBox buatPanelNasabah(Stage primaryStage) {
        TextField txtSearch = new TextField();
        txtSearch.setPromptText("🔍 Cari NIK atau Nama...");
        txtSearch.setPrefWidth(260);

        Button btnAddUser = new Button("+ Tambah Nasabah Baru");
        btnAddUser.setStyle("-fx-background-color: " + ORANYE + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnAddUser.setOnAction(e -> openFormTambahUser(primaryStage));

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label lblJumlah = new Label();
        HBox toolbar = new HBox(10, txtSearch, sp, lblJumlah, btnAddUser);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        tableNasabah = new TableView<>();
        tableNasabah.setPlaceholder(new Label("Belum ada data nasabah. Klik '+ Tambah Nasabah Baru' untuk memulai."));
        tableNasabah.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Nasabah, String> colNik = new TableColumn<>("NIK");
        colNik.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNik()));

        TableColumn<Nasabah, String> colNama = new TableColumn<>("Nama Nasabah");
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));

        TableColumn<Nasabah, String> colHp = new TableColumn<>("No HP");
        colHp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNoHp()));

        TableColumn<Nasabah, String> colJumlah = new TableColumn<>("Jumlah Gadai");
        colJumlah.setCellValueFactory(c -> {
            long n = dbTransaksiList.stream().filter(t -> t.getNasabah().getNik().equals(c.getValue().getNik())).count();
            return new SimpleStringProperty(n + " transaksi");
        });

        TableColumn<Nasabah, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> {
            String nik = c.getValue().getNik();
            boolean adaMenunggak = dbTransaksiList.stream()
                    .anyMatch(t -> t.getNasabah().getNik().equals(nik) && t.isMenunggak(dpSimulasi.getValue()));
            boolean adaAktif = dbTransaksiList.stream()
                    .anyMatch(t -> t.getNasabah().getNik().equals(nik) && !t.isLunas());
            return new SimpleStringProperty(adaMenunggak ? "MENUNGGAK" : adaAktif ? "AKTIF" : "-");
        });
        colStatus.setCellFactory(c -> selBerwarna(App::warnaStatus));

        TableColumn<Nasabah, Void> colAksi = new TableColumn<>("Aksi");
        colAksi.setSortable(false);
        colAksi.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("Lihat Transaksi ➔");
            {
                btn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
                btn.setOnAction(e -> openDetailTransaksiWindow(primaryStage, getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else { HBox box = new HBox(btn); box.setAlignment(Pos.CENTER); setGraphic(box); }
            }
        });

        tableNasabah.getColumns().addAll(colNik, colNama, colHp, colJumlah, colStatus, colAksi);

        FilteredList<Nasabah> filtered = new FilteredList<>(dbNasabahList, p -> true);
        txtSearch.textProperty().addListener((obs, o, v) -> filtered.setPredicate(n -> {
            if (v == null || v.isEmpty()) return true;
            String low = v.toLowerCase();
            return n.getNik().toLowerCase().contains(low) || n.getNama().toLowerCase().contains(low);
        }));
        SortedList<Nasabah> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(tableNasabah.comparatorProperty());
        tableNasabah.setItems(sorted);
        lblJumlah.textProperty().bind(Bindings.size(filtered).asString("%d nasabah"));

        dbTransaksiList.addListener((javafx.collections.ListChangeListener<TransaksiGadai>) c -> tableNasabah.refresh());

        Label lblDaftar = new Label("Daftar Nasabah Terdaftar");
        lblDaftar.setFont(Font.font("System", FontWeight.BOLD, 16));

        VBox box = new VBox(10, lblDaftar, toolbar, tableNasabah);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: #f3f4f6;");
        VBox.setVgrow(tableNasabah, Priority.ALWAYS);
        return box;
    }

    /** Membangun tab Log Transaksi: filter aksi, pencarian, dan tabel catatan. */
    private VBox buatPanelLog() {
        ComboBox<String> cbAksi = new ComboBox<>();
        cbAksi.getItems().add("Semua Aksi");
        for (LogTransaksi.Aksi a : LogTransaksi.Aksi.values()) cbAksi.getItems().add(a.toString());
        cbAksi.setValue("Semua Aksi");

        TextField txtCari = new TextField();
        txtCari.setPromptText("🔍 Cari nama, NIK, ID TRX, atau keterangan...");
        txtCari.setPrefWidth(320);

        Label lblJumlah = new Label();
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox toolbar = new HBox(10, new Label("Filter:"), cbAksi, txtCari, sp, lblJumlah);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableView<LogTransaksi> tableLog = new TableView<>();
        tableLog.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableLog.setPlaceholder(new Label("Belum ada aktivitas yang tercatat."));

        TableColumn<LogTransaksi, String> colWaktu = new TableColumn<>("Waktu");
        colWaktu.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWaktu().format(dtfCetak)));
        colWaktu.setMinWidth(150);

        TableColumn<LogTransaksi, String> colAksiLog = new TableColumn<>("Aksi");
        colAksiLog.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAksi().toString()));
        colAksiLog.setCellFactory(c -> selBerwarna(App::warnaStatus));

        TableColumn<LogTransaksi, String> colId = new TableColumn<>("ID TRX");
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdTransaksi()));

        TableColumn<LogTransaksi, String> colNasabah = new TableColumn<>("Nasabah");
        colNasabah.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaNasabah() + " (" + c.getValue().getNik() + ")"));
        colNasabah.setMinWidth(180);

        TableColumn<LogTransaksi, String> colNominal = new TableColumn<>("Nominal");
        colNominal.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNominal() > 0 ? rpFormat.format(c.getValue().getNominal()) : "-"));

        TableColumn<LogTransaksi, String> colKet = new TableColumn<>("Keterangan");
        colKet.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKeterangan()));
        colKet.setMinWidth(260);

        tableLog.getColumns().addAll(colWaktu, colAksiLog, colId, colNasabah, colNominal, colKet);

        FilteredList<LogTransaksi> filtered = new FilteredList<>(dbLogList, l -> true);
        Runnable terapkan = () -> {
            String aksi = cbAksi.getValue();
            String q = txtCari.getText() == null ? "" : txtCari.getText().toLowerCase();
            filtered.setPredicate(l -> {
                if (!"Semua Aksi".equals(aksi) && !l.getAksi().toString().equals(aksi)) return false;
                if (q.isEmpty()) return true;
                return l.getNamaNasabah().toLowerCase().contains(q) || l.getNik().contains(q)
                        || l.getIdTransaksi().toLowerCase().contains(q) || l.getKeterangan().toLowerCase().contains(q);
            });
        };
        cbAksi.valueProperty().addListener((o, a, b) -> terapkan.run());
        txtCari.textProperty().addListener((o, a, b) -> terapkan.run());
        tableLog.setItems(filtered);
        lblJumlah.textProperty().bind(Bindings.size(filtered).asString("%d catatan"));

        Label lblJudul = new Label("Riwayat Aktivitas Sistem (terbaru di atas)");
        lblJudul.setFont(Font.font("System", FontWeight.BOLD, 16));

        VBox box = new VBox(10, lblJudul, toolbar, tableLog);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: #f3f4f6;");
        VBox.setVgrow(tableLog, Priority.ALWAYS);
        return box;
    }

    // ------------------------------------------------------------------ FORM NASABAH

    /** Membuka form modal pendaftaran nasabah baru. */
    private void openFormTambahUser(Stage parentStage) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        dialog.setTitle("Pendaftaran Nasabah Baru");

        VBox formPanel = new VBox(15);
        formPanel.setPadding(new Insets(20));
        formPanel.setStyle("-fx-background-color: #f9fafb;");

        Label lblErrorMsg = new Label("");
        lblErrorMsg.setTextFill(Color.RED);
        lblErrorMsg.setWrapText(true);
        lblErrorMsg.setVisible(false);
        lblErrorMsg.setManaged(false);

        TextField txtNik = new TextField(); txtNik.setPromptText("16 digit NIK");
        TextField txtNama = new TextField(); txtNama.setPromptText("Nama lengkap sesuai KTP");
        TextField txtNoHp = new TextField(); txtNoHp.setPromptText("08xxxxxxxxxx");

        GridPane grid = new GridPane();
        grid.setVgap(12); grid.setHgap(10);
        Label judul = new Label("Data Nasabah");
        judul.setFont(Font.font("System", FontWeight.BOLD, 14));
        grid.add(judul, 0, 0, 2, 1);
        grid.add(new Label("NIK:"), 0, 1); grid.add(txtNik, 1, 1);
        grid.add(new Label("Nama:"), 0, 2); grid.add(txtNama, 1, 2);
        grid.add(new Label("No HP:"), 0, 3); grid.add(txtNoHp, 1, 3);

        Button btnSimpan = new Button("Simpan Nasabah");
        btnSimpan.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10;");
        btnSimpan.setMaxWidth(Double.MAX_VALUE);

        btnSimpan.setOnAction(e -> {
            String nik = txtNik.getText().trim();
            String nama = txtNama.getText().trim();
            String hp = txtNoHp.getText().trim();
            String error = null;
            if (nik.isEmpty() || nama.isEmpty()) error = "NIK dan Nama wajib diisi!";
            else if (!nik.matches("\\d{16}")) error = "NIK harus berupa 16 digit angka!";
            else if (!hp.isEmpty() && !hp.matches("\\d{9,15}")) error = "No HP harus berupa angka (9-15 digit)!";
            else if (dbNasabahList.stream().anyMatch(n -> n.getNik().equals(nik))) error = "NIK sudah terdaftar di sistem!";

            if (error != null) {
                lblErrorMsg.setText("Error: " + error);
                lblErrorMsg.setVisible(true);
                lblErrorMsg.setManaged(true);
                return;
            }
            Nasabah baru = new Nasabah(nik, nama.toUpperCase(), hp);
            dbNasabahList.add(baru);
            catat(LogTransaksi.Aksi.NASABAH_BARU, "-", baru, 0, "Pendaftaran nasabah baru");
            dialog.close();
        });

        formPanel.getChildren().addAll(lblErrorMsg, grid, btnSimpan);
        dialog.setScene(new Scene(formPanel, 380, 300));
        dialog.showAndWait();
    }

    // ------------------------------------------------------------------ DETAIL TRANSAKSI

    /** Membuka jendela riwayat transaksi satu nasabah beserta pratinjau nota. */
    private void openDetailTransaksiWindow(Stage parentStage, Nasabah nasabah) {
        Stage detailStage = new Stage();
        detailStage.initOwner(parentStage);
        detailStage.setTitle("Detail Transaksi - " + nasabah.getNama());

        FilteredList<TransaksiGadai> userTrxList = new FilteredList<>(dbTransaksiList,
                trx -> trx.getNasabah().getNik().equals(nasabah.getNik()));

        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: #e5e7eb;");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label lblDetail = new Label("Riwayat Transaksi: " + nasabah.getNama() + " (" + nasabah.getNik() + ")");
        lblDetail.setFont(Font.font("System", FontWeight.BOLD, 16));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnTambahTrx = new Button("+ Buat Transaksi Gadai Baru");
        btnTambahTrx.setStyle("-fx-background-color: " + ORANYE + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnTambahTrx.setOnAction(e -> openFormTambahTransaksi(detailStage, nasabah, userTrxList));
        topBar.getChildren().addAll(lblDetail, spacer, btnTambahTrx);

        TableView<TransaksiGadai> tableTrx = new TableView<>(userTrxList);
        tableTrx.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableTrx.setPlaceholder(new Label("Belum ada riwayat gadai untuk nasabah ini."));

        TableColumn<TransaksiGadai, String> colId = new TableColumn<>("ID TRX");
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdTransaksi()));
        TableColumn<TransaksiGadai, String> colTgl = new TableColumn<>("Tanggal");
        colTgl.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTanggalTransaksi().format(df)));
        TableColumn<TransaksiGadai, String> colJenis = new TableColumn<>("Jenis");
        colJenis.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJaminan().getJenis()));
        TableColumn<TransaksiGadai, String> colBarang = new TableColumn<>("Jaminan");
        colBarang.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJaminan().getDeskripsi()));
        colBarang.setMinWidth(170);
        TableColumn<TransaksiGadai, String> colPinjaman = new TableColumn<>("Plafon Cair");
        colPinjaman.setCellValueFactory(c -> new SimpleStringProperty(rpFormat.format(c.getValue().getNominalPinjaman())));
        TableColumn<TransaksiGadai, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(statusTrx(c.getValue())));
        colStatus.setCellFactory(c -> selBerwarna(App::warnaStatus));

        tableTrx.getColumns().addAll(colId, colTgl, colJenis, colBarang, colPinjaman, colStatus);

        VBox centerBox = new VBox(tableTrx);
        centerBox.setPadding(new Insets(10));
        VBox.setVgrow(tableTrx, Priority.ALWAYS);

        // ---- Panel nota
        VBox rightPanel = new VBox(15);
        rightPanel.setPadding(new Insets(15));
        rightPanel.setStyle("-fx-background-color: #f8fafc;");
        rightPanel.setAlignment(Pos.TOP_CENTER);

        VBox notaContainer = new VBox(10);
        notaContainer.setPadding(new Insets(20));
        notaContainer.setStyle("-fx-background-color: white; -fx-border-color: #16a34a; -fx-border-width: 4 0 0 0; -fx-background-radius: 0 0 5 5;");
        notaContainer.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.1)));
        notaContainer.setVisible(false);

        Label titleNota = new Label("PEGADAIAN DIGITAL\nBukti Transaksi Gadai");
        titleNota.setStyle("-fx-font-weight: bold; -fx-text-alignment: center;");
        titleNota.setAlignment(Pos.CENTER);

        Label stampLunas = new Label("LUNAS");
        stampLunas.setStyle("-fx-text-fill: red; -fx-border-color: red; -fx-border-width: 3; -fx-font-size: 30px; -fx-font-weight: bold; -fx-padding: 5;");
        stampLunas.setRotate(-15);
        stampLunas.setVisible(false);
        stampLunas.setTranslateY(150);
        stampLunas.setTranslateX(50);

        Label outTgl = new Label("-"), outId = new Label("-"), outJenis = new Label("-");
        Label outTaksiran = new Label("-"), outPinjaman = new Label("-"), outTenor = new Label("-");
        Label outBunga = new Label("-"), outJatuhTempo = new Label("-"), outCicilan = new Label("-");
        Label outTelahBayar = new Label("-"), outSisaKali = new Label("-"), outSisaTagihan = new Label("-");
        Label outTglCetak = new Label("-");
        Label lblPlafon = new Label("Plafon:");
        outTgl.setStyle("-fx-text-fill: gray; -fx-font-size: 11px;");

        VBox jaminanBox = new VBox(6);

        notaContainer.getChildren().addAll(
                new StackPane(titleNota, stampLunas), outTgl, new Separator(),
                createRow("No. TRX:", outId), new Separator(),
                judulSeksi("DATA JAMINAN"), createRow("Jenis:", outJenis), jaminanBox,
                new Separator(),
                judulSeksi("RINCIAN KEUANGAN"), createRow("Taksiran:", outTaksiran), createRow(lblPlafon, outPinjaman),
                createRow("Tenor:", outTenor), createRow("Bunga/Bln:", outBunga), createRow("Jatuh Tempo:", outJatuhTempo),
                new Separator(), createRow("CICILAN / BLN:", outCicilan), new Separator()
        );

        VBox statusBox = new VBox(5);
        statusBox.setPadding(new Insets(10));
        statusBox.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-border-radius: 5;");
        statusBox.getChildren().addAll(
                createRow("Telah Dibayar:", outTelahBayar), createRow("Sisa Angsuran:", outSisaKali),
                new Separator(), createRow("SISA TAGIHAN:", outSisaTagihan));
        outTglCetak.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280; -fx-padding: 10 0 0 0;");
        notaContainer.getChildren().addAll(statusBox, outTglCetak);

        Button btnBayar = new Button("Bayar Angsuran / Pelunasan");
        btnBayar.setMaxWidth(Double.MAX_VALUE);
        btnBayar.setVisible(false);

        Label lblPetunjuk = new Label("Pilih salah satu transaksi pada tabel untuk melihat nota.");
        lblPetunjuk.setWrapText(true);
        lblPetunjuk.setStyle("-fx-text-fill: #6b7280;");

        rightPanel.getChildren().addAll(new Label("Struk Transaksi Terpilih"), lblPetunjuk, notaContainer, btnBayar);

        ScrollPane scrollRight = new ScrollPane(rightPanel);
        scrollRight.setFitToWidth(true);
        scrollRight.setPrefWidth(370);

        Consumer<TransaksiGadai> tampilkanNota = trx -> {
            if (trx == null) {
                notaContainer.setVisible(false);
                btnBayar.setVisible(false);
                lblPetunjuk.setVisible(true);
                lblPetunjuk.setManaged(true);
                return;
            }
            lblPetunjuk.setVisible(false);
            lblPetunjuk.setManaged(false);
            notaContainer.setVisible(true);
            btnBayar.setVisible(true);

            Jaminan j = trx.getJaminan();
            outId.setText(trx.getIdTransaksi());
            outTgl.setText(trx.getTanggalTransaksi().format(df));
            outJenis.setText(j.getJenis());

            jaminanBox.getChildren().clear();
            for (Map.Entry<String, String> en : j.getRincian().entrySet()) {
                Label v = new Label(en.getValue());
                v.setWrapText(true);
                jaminanBox.getChildren().add(createRow(en.getKey(), v));
            }

            outTaksiran.setText(rpFormat.format(trx.getHargaAwal()));
            lblPlafon.setText("Plafon (" + Math.round(j.getRasioPinjaman() * 100) + "%):");
            outPinjaman.setText(rpFormat.format(trx.getNominalPinjaman()));
            outTenor.setText(trx.getLamaAngsuran() + " Bulan");
            outBunga.setText(trx.getPersentaseBunga() + "%");
            outJatuhTempo.setText(trx.getTanggalTransaksi().plusMonths(trx.getBulanPembayaranKe()).format(df));
            outCicilan.setText(rpFormat.format(trx.getCicilanPerBulan()));
            outTelahBayar.setText(trx.getTelahDibayar() + "x");
            outSisaKali.setText(trx.getSisaAngsuran() + "x");
            outSisaTagihan.setText(rpFormat.format(trx.getSisaTagihan()));
            outTglCetak.setText("Dicetak: " + LocalDateTime.now().format(dtfCetak));

            String dasar = "-fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10; ";
            if (trx.isLunas()) {
                stampLunas.setVisible(true);
                btnBayar.setDisable(true);
                btnBayar.setText("Transaksi Lunas");
                btnBayar.setStyle("-fx-background-color: #22c55e; " + dasar);
            } else {
                stampLunas.setVisible(false);
                btnBayar.setDisable(false);
                if (trx.isMenunggak(dpSimulasi.getValue())) {
                    btnBayar.setStyle("-fx-background-color: " + MERAH + "; " + dasar + "-fx-cursor: hand;");
                    btnBayar.setText("BAYAR TUNGGAKAN!");
                } else {
                    btnBayar.setStyle("-fx-background-color: " + BIRU + "; " + dasar + "-fx-cursor: hand;");
                    btnBayar.setText("Bayar Angsuran / Pelunasan");
                }
            }
        };

        tableTrx.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> tampilkanNota.accept(n));

        ChangeListener<LocalDate> simulasiListener = (o, a, b) -> {
            tableTrx.refresh();
            tampilkanNota.accept(tableTrx.getSelectionModel().getSelectedItem());
        };
        dpSimulasi.valueProperty().addListener(simulasiListener);
        detailStage.setOnHidden(e -> dpSimulasi.valueProperty().removeListener(simulasiListener));

        btnBayar.setOnAction(e -> {
            TransaksiGadai trx = tableTrx.getSelectionModel().getSelectedItem();
            if (trx == null || trx.isLunas()) return;

            Alert dialogBayar = new Alert(Alert.AlertType.CONFIRMATION);
            dialogBayar.setTitle("Pembayaran");
            dialogBayar.setHeaderText("Pembayaran TRX: " + trx.getIdTransaksi());
            dialogBayar.setContentText("Cicilan per bulan : " + rpFormat.format(trx.getCicilanPerBulan())
                    + "\nSisa tagihan      : " + rpFormat.format(trx.getSisaTagihan())
                    + "\nSisa angsuran     : " + trx.getSisaAngsuran() + "x");
            ButtonType btn1Bulan = new ButtonType("Bayar 1 Bulan");
            ButtonType btnLunas = new ButtonType("Pelunasan Total");
            ButtonType btnBatal = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
            dialogBayar.getButtonTypes().setAll(btn1Bulan, btnLunas, btnBatal);

            Optional<ButtonType> result = dialogBayar.showAndWait();
            if (result.isPresent() && result.get() != btnBatal) {
                if (result.get() == btn1Bulan) {
                    double nominal = trx.getCicilanPerBulan();
                    trx.bayarAngsuran();
                    if (trx.isLunas()) {
                        catat(LogTransaksi.Aksi.PELUNASAN, trx.getIdTransaksi(), nasabah, nominal,
                                "Angsuran terakhir (ke-" + trx.getTelahDibayar() + "), kontrak lunas");
                    } else {
                        catat(LogTransaksi.Aksi.BAYAR_ANGSURAN, trx.getIdTransaksi(), nasabah, nominal,
                                "Angsuran ke-" + trx.getTelahDibayar() + " dari " + trx.getLamaAngsuran()
                                        + ", sisa " + trx.getSisaAngsuran() + "x");
                    }
                } else {
                    double nominal = trx.getSisaTagihan();
                    int sisa = trx.getSisaAngsuran();
                    for (int i = 0; i < sisa; i++) trx.bayarAngsuran();
                    catat(LogTransaksi.Aksi.PELUNASAN, trx.getIdTransaksi(), nasabah, nominal,
                            "Pelunasan total (" + sisa + " angsuran sekaligus)");
                }
                tableTrx.refresh();
                tableNasabah.refresh();
                tampilkanNota.accept(trx);
            }
        });

        BorderPane rootDetail = new BorderPane();
        rootDetail.setTop(topBar);
        rootDetail.setCenter(centerBox);
        rootDetail.setRight(scrollRight);

        detailStage.setScene(new Scene(rootDetail, 1050, 650));
        detailStage.show();
    }

    // ------------------------------------------------------------------ FORM GADAI

    private static final String[] PILIHAN_JENIS = {"Emas", "HP", "Laptop", "BPKB Motor", "BPKB Mobil"};

    /**
     * Membuka form kontrak gadai baru. Kolom isian berubah sesuai jenis jaminan,
     * dan panel simulasi di bagian bawah menghitung taksiran, plafon, serta cicilan secara langsung.
     */
    private void openFormTambahTransaksi(Stage parentStage, Nasabah nasabah, FilteredList<TransaksiGadai> userTrxList) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        dialog.setTitle("Buat Transaksi Gadai - " + nasabah.getNama());

        VBox formPanel = new VBox(15);
        formPanel.setPadding(new Insets(20));

        Label lblErrorMsg = new Label("");
        lblErrorMsg.setTextFill(Color.RED);
        lblErrorMsg.setWrapText(true);
        lblErrorMsg.setVisible(false);
        lblErrorMsg.setManaged(false);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll(PILIHAN_JENIS);
        cbJenis.setValue("Emas");
        cbJenis.setMaxWidth(Double.MAX_VALUE);

        ComboBox<Integer> cbTenor = new ComboBox<>();
        cbTenor.getItems().addAll(3, 6, 12);
        cbTenor.setValue(3);
        cbTenor.setMaxWidth(Double.MAX_VALUE);

        TextField txtKode = new TextField();
        TextField[] f = {new TextField(), new TextField(), new TextField(), new TextField()};
        Label[] lb = {new Label(), new Label(), new Label(), new Label()};

        GridPane grid = new GridPane();
        grid.setVgap(10); grid.setHgap(10);
        grid.add(new Label("Jenis Jaminan:"), 0, 0); grid.add(cbJenis, 1, 0);
        grid.add(new Label("Kode Barang:"), 0, 1); grid.add(txtKode, 1, 1);
        for (int i = 0; i < 4; i++) { grid.add(lb[i], 0, 2 + i); grid.add(f[i], 1, 2 + i); }
        grid.add(new Label("Tenor (Bulan):"), 0, 6); grid.add(cbTenor, 1, 6);
        ColumnConstraints c0 = new ColumnConstraints(110);
        ColumnConstraints c1 = new ColumnConstraints(250);
        grid.getColumnConstraints().addAll(c0, c1);

        // Panel simulasi
        Label lblTaksiran = new Label("-"), lblPlafon = new Label("-"), lblCicilan = new Label("-"), lblRasio = new Label("Plafon:");
        VBox simBox = new VBox(6, judulSeksi("SIMULASI PINJAMAN"),
                createRow("Taksiran:", lblTaksiran), createRow(lblRasio, lblPlafon), createRow("Cicilan / bulan:", lblCicilan));
        simBox.setPadding(new Insets(10));
        simBox.setStyle("-fx-background-color: #f0fdf4; -fx-border-color: #86efac; -fx-border-radius: 5;");

        Runnable aturFormulir = () -> {
            String jenis = cbJenis.getValue();
            String[] label;
            String[] prompt;
            switch (jenis) {
                case "Emas":
                    label = new String[]{"Berat (gram):", "Karat (1-24):", null, null};
                    prompt = new String[]{"Misal: 10.5", "Misal: 24", null, null};
                    txtKode.setPromptText("Misal: LM01");
                    break;
                case "BPKB Motor": case "BPKB Mobil":
                    label = new String[]{"Merk / Tipe:", "Tahun Pembuatan:", "No. Polisi:", "Harga Pasar (Rp):"};
                    prompt = new String[]{"Misal: Honda Vario 150", "Misal: 2020", "Misal: L 1234 AB", "Misal: 20000000"};
                    txtKode.setPromptText("Misal: BP01");
                    break;
                default: // HP / Laptop
                    label = new String[]{"Merk / Model:", "Harga Baru (Rp):", "Usia Pakai (thn):", null};
                    prompt = new String[]{"Misal: Samsung S23", "Misal: 12000000", "Misal: 1", null};
                    txtKode.setPromptText("Misal: EL01");
            }
            for (int i = 0; i < 4; i++) {
                boolean ada = label[i] != null;
                lb[i].setText(ada ? label[i] : "");
                f[i].setPromptText(ada ? prompt[i] : "");
                lb[i].setVisible(ada); lb[i].setManaged(ada);
                f[i].setVisible(ada); f[i].setManaged(ada);
                f[i].clear();
            }
            lblRasio.setText("Plafon (" + (jenis.equals("Emas") ? "85" : jenis.startsWith("BPKB") ? "75" : "70") + "%):");
        };

        Runnable perbaruiSimulasi = () -> {
            try {
                Jaminan j = buatJaminan(cbJenis.getValue(), txtKode.getText(), f);
                TransaksiGadai pratinjau = pegadaian.terimaGadai(nasabah, j, cbTenor.getValue());
                lblTaksiran.setText(rpFormat.format(j.getTaksiran()));
                lblPlafon.setText(rpFormat.format(pratinjau.getNominalPinjaman()));
                lblCicilan.setText(rpFormat.format(pratinjau.getCicilanPerBulan()) + "  (bunga " + pratinjau.getPersentaseBunga() + "%/bln)");
            } catch (RuntimeException ex) {
                lblTaksiran.setText("-"); lblPlafon.setText("-"); lblCicilan.setText("-");
            }
        };

        cbJenis.valueProperty().addListener((o, a, b) -> { aturFormulir.run(); perbaruiSimulasi.run(); });
        cbTenor.valueProperty().addListener((o, a, b) -> perbaruiSimulasi.run());
        txtKode.textProperty().addListener((o, a, b) -> perbaruiSimulasi.run());
        for (TextField t : f) t.textProperty().addListener((o, a, b) -> perbaruiSimulasi.run());
        aturFormulir.run();

        Button btnSimpan = new Button("Simpan Transaksi");
        btnSimpan.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10;");
        btnSimpan.setMaxWidth(Double.MAX_VALUE);

        btnSimpan.setOnAction(e -> {
            try {
                if (userTrxList.stream().anyMatch(t -> t.isMenunggak(dpSimulasi.getValue()))) {
                    String alasan = "Nasabah memiliki cicilan MENUNGGAK. Lunasi tunggakan terlebih dahulu!";
                    catat(LogTransaksi.Aksi.DITOLAK, "-", nasabah, 0, "Gadai baru ditolak: ada cicilan menunggak");
                    lblErrorMsg.setText("DITOLAK: " + alasan);
                    lblErrorMsg.setVisible(true); lblErrorMsg.setManaged(true);
                    return;
                }
                Jaminan jaminan = buatJaminan(cbJenis.getValue(), txtKode.getText(), f);
                TransaksiGadai trx = pegadaian.terimaGadai(nasabah, jaminan, cbTenor.getValue());
                dbTransaksiList.add(trx);
                catat(LogTransaksi.Aksi.GADAI_BARU, trx.getIdTransaksi(), nasabah, trx.getNominalPinjaman(),
                        jaminan.getDeskripsi() + ", tenor " + trx.getLamaAngsuran() + " bln");
                dialog.close();
            } catch (NumberFormatException ex) {
                lblErrorMsg.setText("Error: Pastikan semua isian angka (berat, karat, harga, tahun, usia) berisi angka yang valid!");
                lblErrorMsg.setVisible(true); lblErrorMsg.setManaged(true);
            } catch (IllegalArgumentException ex) {
                lblErrorMsg.setText("Error: " + ex.getMessage());
                lblErrorMsg.setVisible(true); lblErrorMsg.setManaged(true);
            }
        });

        formPanel.getChildren().addAll(lblErrorMsg, grid, simBox, btnSimpan);
        dialog.setScene(new Scene(formPanel, 410, 560));
        dialog.showAndWait();
    }

    /**
     * Membuat objek Jaminan yang sesuai dari isian formulir.
     * Inilah satu-satunya tempat GUI mengetahui kelas konkret; sisanya memakai interface Jaminan.
     *
     * @throws NumberFormatException Jika isian angka tidak valid.
     * @throws IllegalArgumentException Jika data melanggar aturan jaminan.
     */
    private Jaminan buatJaminan(String jenis, String kodeInput, TextField[] f) {
        String kode = kodeInput == null ? "" : kodeInput.trim().toUpperCase();
        switch (jenis) {
            case "Emas":
                return new Emas(kode, desimal(f[0].getText()), Integer.parseInt(f[1].getText().trim()));
            case "HP":
                return new BarangElektronik(kode, BarangElektronik.Tipe.HP, f[0].getText().trim(),
                        rupiah(f[1].getText()), Integer.parseInt(f[2].getText().trim()));
            case "Laptop":
                return new BarangElektronik(kode, BarangElektronik.Tipe.LAPTOP, f[0].getText().trim(),
                        rupiah(f[1].getText()), Integer.parseInt(f[2].getText().trim()));
            case "BPKB Motor":
                return new Bpkb(kode, Bpkb.Kendaraan.MOTOR, f[0].getText().trim(), Integer.parseInt(f[1].getText().trim()),
                        f[2].getText().trim().toUpperCase(), rupiah(f[3].getText()));
            case "BPKB Mobil":
                return new Bpkb(kode, Bpkb.Kendaraan.MOBIL, f[0].getText().trim(), Integer.parseInt(f[1].getText().trim()),
                        f[2].getText().trim().toUpperCase(), rupiah(f[3].getText()));
            default:
                throw new IllegalArgumentException("Jenis jaminan tidak dikenal.");
        }
    }

    private double desimal(String s) { return Double.parseDouble(s.trim().replace(',', '.')); }

    /** Membaca nominal rupiah, mengabaikan titik/koma/"Rp" pemisah ribuan. */
    private double rupiah(String s) { return Double.parseDouble(s.replaceAll("[^0-9]", "")); }

    // ------------------------------------------------------------------ HELPER UI

    private Label judulSeksi(String teks) {
        Label l = new Label(teks);
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #166534;");
        return l;
    }

    private HBox createRow(String labelText, Label valueLabel) {
        return createRow(new Label(labelText), valueLabel);
    }

    private HBox createRow(Label lbl, Label valueLabel) {
        lbl.setStyle("-fx-text-fill: #4b5563;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return new HBox(lbl, spacer, valueLabel);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
