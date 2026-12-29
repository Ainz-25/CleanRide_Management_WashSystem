package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WashManagementApp extends JFrame {
    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_LIST = "LIST";
    private static final String CARD_FORM = "FORM";
    private static final String CARD_REPORT = "REPORT";

    private static final String TYPE_CAR = "CarWash";
    private static final String TYPE_MOTOR = "MotorcycleWash";

    private static final String STATUS_WAITING = "Menunggu";
    private static final String STATUS_WASHING = "Dicuci";
    private static final String STATUS_DONE = "Selesai";

    private static final String FONT_FAMILY = "Segoe UI";

    private static final Color SIDEBAR_BG = new Color(15, 23, 42);
    private static final Color SIDEBAR_ACTIVE = new Color(30, 41, 59);
    private static final Color SIDEBAR_TEXT = new Color(203, 213, 225);
    private static final Color CANVAS_BG = new Color(241, 245, 249);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(226, 232, 240);
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color PRIMARY_BLUE = new Color(37, 99, 235);
    private static final Color PRIMARY_BLUE_HOVER = new Color(29, 78, 216);
    private static final Color ACCENT_SKY = new Color(14, 165, 233);
    private static final Color ACCENT_EMERALD = new Color(5, 150, 105);
    private static final Color ACCENT_EMERALD_HOVER = new Color(4, 120, 87);
    private static final Color ACCENT_AMBER = new Color(217, 119, 6);
    private static final Color ACCENT_RED = new Color(220, 38, 38);
    private static final Color ACCENT_RED_HOVER = new Color(185, 28, 28);
    private static final Color SECONDARY_SLATE = new Color(71, 85, 105);
    private static final Color SECONDARY_SLATE_HOVER = new Color(51, 65, 85);
    private static final Color TABLE_HEADER_BG = new Color(30, 41, 59);
    private static final Color TABLE_STRIPE_BG = new Color(248, 250, 252);
    private static final Color TABLE_SELECT_BG = new Color(219, 234, 254);

    private static final NumberFormat RUPIAH_FORMAT = NumberFormat.getIntegerInstance(new Locale("id", "ID"));

    private final TransactionRepository repository;
    private final List<WashPackage> packageCatalog;
    private final Map<String, Integer> packagePriceMap = new LinkedHashMap<>();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();

    private JLabel dashTotalTxLabel;
    private JLabel dashCarCountLabel;
    private JLabel dashMotorCountLabel;
    private JLabel dashTotalRevenueLabel;

    private JTextField searchField;
    private JComboBox<String> sortCombo;
    private DefaultTableModel listTableModel;
    private JTable listTable;
    private JLabel listCountLabel;

    private JLabel formTitleLabel;
    private JTextField idField;
    private JTextField tanggalField;
    private JTextField namaField;
    private JTextField nopolField;
    private JComboBox<String> jenisCombo;
    private JComboBox<String> paketCombo;
    private JTextField hargaField;
    private JComboBox<String> statusCombo;
    private boolean isEditMode = false;
    private boolean suppressAutoPrice = false;

    private JLabel repDoneCountLabel;
    private JLabel repRealizedLabel;
    private JLabel repInProgressLabel;
    private JLabel repCarDetailLabel;
    private JLabel repMotorDetailLabel;
    private RevenueBarPanel revenueBarPanel;
    private DefaultTableModel reportTableModel;

    public WashManagementApp() {
        this.repository = new TransactionRepository();
        this.packageCatalog = buildPackageCatalog();
        for (WashPackage pkg : packageCatalog) {
            packagePriceMap.put(packageKey(pkg.vehicleType, pkg.name), pkg.price);
        }

        setTitle("CleanRide - Sistem Manajemen CarWash & MotorcycleWash");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 760);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);

        initLayout();
        refreshAllViews();
        showCard(CARD_DASHBOARD);
    }

    private List<WashPackage> buildPackageCatalog() {
        return List.of(
                new WashPackage(TYPE_CAR, "Express Wash", 40000,
                        "Cuci bodi luar cepat, semir ban, dan lap microfiber."),
                new WashPackage(TYPE_CAR, "Snow Wash + Vacuum", 65000,
                        "Busa salju pH netral, vacuum interior lengkap, dan semir ban."),
                new WashPackage(TYPE_CAR, "Full Detailing", 150000,
                        "Pembersihan mendalam eksterior, interior, serta wax pelindung."),
                new WashPackage(TYPE_MOTOR, "Cuci Reguler", 15000,
                        "Cuci bodi standar bersih, bilas tekanan aman, dan semir ban."),
                new WashPackage(TYPE_MOTOR, "Cuci Steam & Wax", 35000,
                        "Semprot uap area kolong, busa salju lembut, dan lapisan wax."),
                new WashPackage(TYPE_MOTOR, "Salon Motor Premium", 75000,
                        "Detailing bodi menyeluruh, poles ringan, dan coating kilap.")
        );
    }

    private void initLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CANVAS_BG);

        root.add(buildSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(CANVAS_BG);
        contentPanel.add(buildDashboardPage(), CARD_DASHBOARD);
        contentPanel.add(buildListPage(), CARD_LIST);
        contentPanel.add(buildFormPage(), CARD_FORM);
        contentPanel.add(buildReportPage(), CARD_REPORT);
        root.add(contentPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(238, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));

        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("CleanRide");
        logo.setFont(font(Font.BOLD, 24));
        logo.setForeground(Color.WHITE);

        JLabel tagline = new JLabel("CarWash & MotorcycleWash");
        tagline.setFont(font(Font.PLAIN, 12));
        tagline.setForeground(new Color(148, 163, 184));

        brandPanel.add(logo);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(tagline);
        brandPanel.add(Box.createVerticalStrut(28));

        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));

        addNavButton(navPanel, CARD_DASHBOARD, "Dashboard");
        navPanel.add(Box.createVerticalStrut(6));
        addNavButton(navPanel, CARD_LIST, "List Data");
        navPanel.add(Box.createVerticalStrut(6));
        addNavButton(navPanel, CARD_FORM, "Form Input / Edit");
        navPanel.add(Box.createVerticalStrut(6));
        addNavButton(navPanel, CARD_REPORT, "Laporan & Riwayat");

        JPanel topGroup = new JPanel(new BorderLayout());
        topGroup.setOpaque(false);
        topGroup.add(brandPanel, BorderLayout.NORTH);
        topGroup.add(navPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel();
        footerPanel.setOpaque(false);
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));
        footerPanel.setBorder(new EmptyBorder(12, 8, 4, 8));

        JLabel fileInfo = new JLabel("Penyimpanan: data_transaksi.csv");
        fileInfo.setFont(font(Font.PLAIN, 11));
        fileInfo.setForeground(new Color(148, 163, 184));

        JLabel courseInfo = new JLabel("UAP Pemrograman Lanjut");
        courseInfo.setFont(font(Font.BOLD, 11));
        courseInfo.setForeground(new Color(203, 213, 225));

        footerPanel.add(courseInfo);
        footerPanel.add(Box.createVerticalStrut(3));
        footerPanel.add(fileInfo);

        sidebar.add(topGroup, BorderLayout.NORTH);
        sidebar.add(footerPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel container, String cardKey, String label) {
        NavButton btn = new NavButton(label);
        btn.addActionListener(e -> {
            if (CARD_FORM.equals(cardKey)) {
                prepareCreateForm(null);
            }
            showCard(cardKey);
        });
        navButtons.put(cardKey, btn);
        container.add(btn);
    }

    private void showCard(String cardKey) {
        for (Map.Entry<String, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(cardKey));
        }
        refreshAllViews();
        cardLayout.show(contentPanel, cardKey);
    }

    private JPanel buildDashboardPage() {
        JPanel page = createPageShell();

        RoundedButton quickAddBtn = new RoundedButton("+ Transaksi Baru", PRIMARY_BLUE, PRIMARY_BLUE_HOVER, Color.WHITE, 10);
        quickAddBtn.setPreferredSize(new Dimension(168, 40));
        quickAddBtn.addActionListener(e -> {
            prepareCreateForm(null);
            showCard(CARD_FORM);
        });

        page.add(createPageHeader(
                "Dashboard CleanRide",
                "Ringkasan operasional harian dan katalog paket cuci cepat",
                quickAddBtn
        ), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 122));

        dashTotalTxLabel = new JLabel("0");
        dashCarCountLabel = new JLabel("0");
        dashMotorCountLabel = new JLabel("0");
        dashTotalRevenueLabel = new JLabel("Rp 0");

        statsGrid.add(createStatCard("Total Transaksi", dashTotalTxLabel, "Seluruh catatan aktif", PRIMARY_BLUE));
        statsGrid.add(createStatCard("CarWash", dashCarCountLabel, "Transaksi kendaraan mobil", ACCENT_SKY));
        statsGrid.add(createStatCard("MotorcycleWash", dashMotorCountLabel, "Transaksi kendaraan motor", ACCENT_EMERALD));
        statsGrid.add(createStatCard("Total Estimasi Pendapatan", dashTotalRevenueLabel, "Akumulasi semua status", ACCENT_AMBER));

        JLabel catalogHeading = new JLabel("Katalog Paket Cuci (3 Mobil & 3 Motor)");
        catalogHeading.setFont(font(Font.BOLD, 17));
        catalogHeading.setForeground(TEXT_PRIMARY);
        catalogHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel catalogGrid = new JPanel(new GridLayout(2, 3, 16, 16));
        catalogGrid.setOpaque(false);
        catalogGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (WashPackage pkg : packageCatalog) {
            catalogGrid.add(createPackageCard(pkg));
        }

        body.add(statsGrid);
        body.add(Box.createVerticalStrut(24));
        body.add(catalogHeading);
        body.add(Box.createVerticalStrut(12));
        body.add(catalogGrid);

        JScrollPane dashScroll = new JScrollPane(body);
        dashScroll.setBorder(null);
        dashScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        dashScroll.getViewport().setBackground(CANVAS_BG);
        dashScroll.getVerticalScrollBar().setUnitIncrement(16);

        page.add(dashScroll, BorderLayout.CENTER);
        return page;
    }

    private JPanel createPackageCard(WashPackage pkg) {
        RoundedPanel card = new RoundedPanel(14, CARD_BG, BORDER_COLOR);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        boolean isCar = TYPE_CAR.equals(pkg.vehicleType);
        Color badgeBg = isCar ? new Color(219, 234, 254) : new Color(209, 250, 229);
        Color badgeFg = isCar ? new Color(29, 78, 216) : new Color(4, 120, 87);

        JLabel badge = new JLabel(pkg.vehicleType);
        badge.setFont(font(Font.BOLD, 11));
        badge.setForeground(badgeFg);
        badge.setOpaque(true);
        badge.setBackground(badgeBg);
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.add(badge);

        JLabel nameLabel = new JLabel(pkg.name);
        nameLabel.setFont(font(Font.BOLD, 16));
        nameLabel.setForeground(TEXT_PRIMARY);

        JTextArea descArea = new JTextArea(pkg.description);
        descArea.setFont(font(Font.PLAIN, 12));
        descArea.setForeground(TEXT_SECONDARY);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setBorder(null);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        descArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(badgeRow);
        center.add(Box.createVerticalStrut(10));
        center.add(nameLabel);
        center.add(Box.createVerticalStrut(6));
        center.add(descArea);

        JLabel priceLabel = new JLabel(formatRupiah(pkg.price));
        priceLabel.setFont(font(Font.BOLD, 18));
        priceLabel.setForeground(isCar ? PRIMARY_BLUE : ACCENT_EMERALD);

        Color btnBg = isCar ? PRIMARY_BLUE : ACCENT_EMERALD;
        Color btnHover = isCar ? PRIMARY_BLUE_HOVER : ACCENT_EMERALD_HOVER;
        RoundedButton chooseBtn = new RoundedButton("Input Paket Ini", btnBg, btnHover, Color.WHITE, 9);
        chooseBtn.setPreferredSize(new Dimension(0, 36));
        chooseBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        chooseBtn.addActionListener(e -> {
            prepareCreateForm(pkg);
            showCard(CARD_FORM);
        });

        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        chooseBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(priceLabel);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(chooseBtn);

        card.add(center, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildListPage() {
        JPanel page = createPageShell();

        RoundedButton addBtn = new RoundedButton("+ Tambah Baru", PRIMARY_BLUE, PRIMARY_BLUE_HOVER, Color.WHITE, 10);
        addBtn.setPreferredSize(new Dimension(150, 38));
        addBtn.addActionListener(e -> {
            prepareCreateForm(null);
            showCard(CARD_FORM);
        });

        page.add(createPageHeader(
                "List Data Transaksi",
                "Cari, urutkan, perbarui, dan hapus data transaksi cuci kendaraan",
                addBtn
        ), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        RoundedPanel toolbarCard = new RoundedPanel(12, CARD_BG, BORDER_COLOR);
        toolbarCard.setLayout(new BoxLayout(toolbarCard, BoxLayout.Y_AXIS));
        toolbarCard.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel filterLeft = new JPanel(new GridBagLayout());
        filterLeft.setOpaque(false);
        filterLeft.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints tGbc = new GridBagConstraints();
        tGbc.insets = new Insets(0, 0, 0, 10);
        tGbc.anchor = GridBagConstraints.WEST;

        JLabel searchLbl = new JLabel("Cari:");
        searchLbl.setFont(font(Font.BOLD, 13));
        searchLbl.setForeground(TEXT_PRIMARY);

        searchField = new JTextField();
        styleInputField(searchField);
        searchField.setPreferredSize(new Dimension(220, 36));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshListTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshListTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshListTable();
            }
        });

        JLabel sortLbl = new JLabel("Urutkan:");
        sortLbl.setFont(font(Font.BOLD, 13));
        sortLbl.setForeground(TEXT_PRIMARY);

        sortCombo = new JComboBox<>(new String[]{
                TransactionRepository.SORT_TERBARU,
                TransactionRepository.SORT_ID_ASC,
                TransactionRepository.SORT_NAMA_ASC,
                TransactionRepository.SORT_HARGA_DESC,
                TransactionRepository.SORT_HARGA_ASC
        });
        sortCombo.setFont(font(Font.PLAIN, 13));
        sortCombo.setPreferredSize(new Dimension(175, 36));
        sortCombo.addActionListener(e -> refreshListTable());

        RoundedButton resetBtn = new RoundedButton("Reset", SECONDARY_SLATE, SECONDARY_SLATE_HOVER, Color.WHITE, 9);
        resetBtn.setPreferredSize(new Dimension(88, 36));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            sortCombo.setSelectedIndex(0);
            refreshListTable();
        });

        tGbc.gridx = 0;
        tGbc.weightx = 0;
        tGbc.fill = GridBagConstraints.NONE;
        filterLeft.add(searchLbl, tGbc);

        tGbc.gridx = 1;
        tGbc.weightx = 1.0;
        tGbc.fill = GridBagConstraints.HORIZONTAL;
        filterLeft.add(searchField, tGbc);

        tGbc.gridx = 2;
        tGbc.weightx = 0;
        tGbc.fill = GridBagConstraints.NONE;
        filterLeft.add(sortLbl, tGbc);

        tGbc.gridx = 3;
        filterLeft.add(sortCombo, tGbc);

        tGbc.gridx = 4;
        tGbc.insets = new Insets(0, 0, 0, 0);
        filterLeft.add(resetBtn, tGbc);

        JPanel actionRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionRight.setOpaque(false);
        actionRight.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton editBtn = new RoundedButton("Edit Terpilih", ACCENT_EMERALD, ACCENT_EMERALD_HOVER, Color.WHITE, 9);
        editBtn.setPreferredSize(new Dimension(126, 36));
        editBtn.addActionListener(e -> handleEditSelected());

        RoundedButton deleteBtn = new RoundedButton("Hapus Terpilih", ACCENT_RED, ACCENT_RED_HOVER, Color.WHITE, 9);
        deleteBtn.setPreferredSize(new Dimension(136, 36));
        deleteBtn.addActionListener(e -> handleDeleteSelected());

        actionRight.add(editBtn);
        actionRight.add(deleteBtn);

        toolbarCard.add(filterLeft);
        toolbarCard.add(Box.createVerticalStrut(10));
        toolbarCard.add(actionRight);

        String[] columns = {"ID", "Tanggal", "Nama Pelanggan", "No. Polisi", "Jenis", "Paket Cuci", "Harga", "Status"};
        listTableModel = createReadOnlyModel(columns);
        listTable = createStyledTable(listTableModel);
        listTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && listTable.getSelectedRow() != -1) {
                    handleEditSelected();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(listTable);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        RoundedPanel tableCard = new RoundedPanel(12, CARD_BG, BORDER_COLOR);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        listCountLabel = new JLabel("Menampilkan 0 dari 0 transaksi");
        listCountLabel.setFont(font(Font.PLAIN, 12));
        listCountLabel.setForeground(TEXT_SECONDARY);
        tableCard.add(listCountLabel, BorderLayout.SOUTH);

        body.add(toolbarCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildFormPage() {
        JPanel page = createPageShell();

        formTitleLabel = new JLabel("Tambah Transaksi Baru");
        formTitleLabel.setFont(font(Font.BOLD, 24));
        formTitleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Lengkapi data pelanggan dan layanan cuci kendaraan");
        subtitle.setFont(font(Font.PLAIN, 13));
        subtitle.setForeground(TEXT_SECONDARY);

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(formTitleLabel);
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(subtitle);

        RoundedButton backBtn = new RoundedButton("Kembali ke List", SECONDARY_SLATE, SECONDARY_SLATE_HOVER, Color.WHITE, 10);
        backBtn.setPreferredSize(new Dimension(148, 38));
        backBtn.addActionListener(e -> showCard(CARD_LIST));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        header.add(headerText, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);
        page.add(header, BorderLayout.NORTH);

        RoundedPanel formCard = new RoundedPanel(14, CARD_BG, BORDER_COLOR);
        formCard.setLayout(new BorderLayout(0, 18));
        formCard.setBorder(new EmptyBorder(26, 30, 26, 30));

        JPanel fieldsGrid = new JPanel(new GridBagLayout());
        fieldsGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        idField = new JTextField();
        styleInputField(idField);
        idField.setEditable(false);
        idField.setBackground(new Color(241, 245, 249));
        idField.setForeground(TEXT_SECONDARY);

        tanggalField = new JTextField();
        styleInputField(tanggalField);

        namaField = new JTextField();
        styleInputField(namaField);

        nopolField = new JTextField();
        styleInputField(nopolField);

        jenisCombo = new JComboBox<>(new String[]{TYPE_CAR, TYPE_MOTOR});
        jenisCombo.setFont(font(Font.PLAIN, 13));
        jenisCombo.setPreferredSize(new Dimension(200, 38));

        paketCombo = new JComboBox<>();
        paketCombo.setFont(font(Font.PLAIN, 13));
        paketCombo.setPreferredSize(new Dimension(200, 38));

        hargaField = new JTextField();
        styleInputField(hargaField);

        statusCombo = new JComboBox<>(new String[]{STATUS_WAITING, STATUS_WASHING, STATUS_DONE});
        statusCombo.setFont(font(Font.PLAIN, 13));
        statusCombo.setPreferredSize(new Dimension(200, 38));

        jenisCombo.addActionListener(e -> {
            updatePaketOptions((String) jenisCombo.getSelectedItem(), null);
            if (!suppressAutoPrice) {
                applyDefaultPrice();
            }
        });
        paketCombo.addActionListener(e -> {
            if (!suppressAutoPrice) {
                applyDefaultPrice();
            }
        });

        addFormPair(fieldsGrid, gbc, 0, "ID Transaksi (Otomatis)", idField, "Tanggal (YYYY-MM-DD)", tanggalField);
        addFormPair(fieldsGrid, gbc, 1, "Nama Pelanggan", namaField, "Nomor Polisi", nopolField);
        addFormPair(fieldsGrid, gbc, 2, "Jenis Kendaraan", jenisCombo, "Paket Cuci", paketCombo);
        addFormPair(fieldsGrid, gbc, 3, "Harga (Rp - bisa diedit)", hargaField, "Status Pengerjaan", statusCombo);

        JTextArea helperNote = new JTextArea(
                "Catatan: Harga terisi otomatis sesuai paket tetapi tetap dapat diubah. "
                        + "Karakter koma pada teks otomatis disanitasi menjadi titik koma (;) agar CSV tetap rapi."
        );
        helperNote.setFont(font(Font.PLAIN, 12));
        helperNote.setForeground(TEXT_SECONDARY);
        helperNote.setLineWrap(true);
        helperNote.setWrapStyleWord(true);
        helperNote.setEditable(false);
        helperNote.setOpaque(false);
        helperNote.setBorder(null);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonRow.setOpaque(false);

        RoundedButton resetFormBtn = new RoundedButton("Reset Form", SECONDARY_SLATE, SECONDARY_SLATE_HOVER, Color.WHITE, 10);
        resetFormBtn.setPreferredSize(new Dimension(126, 40));
        resetFormBtn.addActionListener(e -> {
            if (isEditMode) {
                WashTransaction existing = repository.findById(idField.getText());
                if (existing != null) {
                    prepareEditForm(existing);
                }
            } else {
                prepareCreateForm(null);
            }
        });

        RoundedButton saveBtn = new RoundedButton("Simpan Transaksi", PRIMARY_BLUE, PRIMARY_BLUE_HOVER, Color.WHITE, 10);
        saveBtn.setPreferredSize(new Dimension(164, 40));
        saveBtn.addActionListener(e -> handleSaveTransaction());

        buttonRow.add(resetFormBtn);
        buttonRow.add(saveBtn);

        JPanel bottomBar = new JPanel(new BorderLayout(0, 12));
        bottomBar.setOpaque(false);
        bottomBar.add(helperNote, BorderLayout.NORTH);
        bottomBar.add(buttonRow, BorderLayout.SOUTH);

        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(bottomBar, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(formCard, BorderLayout.NORTH);

        page.add(wrapper, BorderLayout.CENTER);
        prepareCreateForm(null);
        return page;
    }

    private void addFormPair(
            JPanel grid,
            GridBagConstraints gbc,
            int row,
            String leftLabel,
            JComponent leftComp,
            String rightLabel,
            JComponent rightComp
    ) {
        gbc.gridy = row * 2;
        gbc.gridx = 0;
        JLabel lLbl = new JLabel(leftLabel);
        lLbl.setFont(font(Font.BOLD, 13));
        lLbl.setForeground(TEXT_PRIMARY);
        grid.add(lLbl, gbc);

        gbc.gridx = 1;
        JLabel rLbl = new JLabel(rightLabel);
        rLbl.setFont(font(Font.BOLD, 13));
        rLbl.setForeground(TEXT_PRIMARY);
        grid.add(rLbl, gbc);

        gbc.gridy = row * 2 + 1;
        gbc.gridx = 0;
        grid.add(leftComp, gbc);

        gbc.gridx = 1;
        grid.add(rightComp, gbc);
    }

    private JPanel buildReportPage() {
        JPanel page = createPageShell();

        RoundedButton refreshBtn = new RoundedButton("Muat Ulang Data", SECONDARY_SLATE, SECONDARY_SLATE_HOVER, Color.WHITE, 10);
        refreshBtn.setPreferredSize(new Dimension(150, 38));
        refreshBtn.addActionListener(e -> refreshAllViews());

        page.add(createPageHeader(
                "Laporan & Riwayat Selesai",
                "Ringkasan pendapatan terealisasi, breakdown jenis kendaraan, dan riwayat selesai",
                refreshBtn
        ), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);

        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JPanel summaryGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        summaryGrid.setOpaque(false);
        summaryGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        repDoneCountLabel = new JLabel("0");
        repRealizedLabel = new JLabel("Rp 0");
        repInProgressLabel = new JLabel("Rp 0");

        summaryGrid.add(createStatCard("Jumlah Transaksi Selesai", repDoneCountLabel, "Berstatus Selesai", ACCENT_EMERALD));
        summaryGrid.add(createStatCard("Pendapatan Terealisasi", repRealizedLabel, "Transaksi Selesai", PRIMARY_BLUE));
        summaryGrid.add(createStatCard("Pendapatan Dalam Proses", repInProgressLabel, "Status Menunggu & Dicuci", ACCENT_AMBER));

        RoundedPanel breakdownCard = new RoundedPanel(12, CARD_BG, BORDER_COLOR);
        breakdownCard.setLayout(new BorderLayout(0, 10));
        breakdownCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        breakdownCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        breakdownCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));

        JLabel breakdownTitle = new JLabel("Breakdown Pendapatan: CarWash vs MotorcycleWash (Terealisasi)");
        breakdownTitle.setFont(font(Font.BOLD, 14));
        breakdownTitle.setForeground(TEXT_PRIMARY);

        revenueBarPanel = new RevenueBarPanel();
        revenueBarPanel.setPreferredSize(new Dimension(0, 22));

        JPanel detailRow = new JPanel(new GridLayout(1, 2, 16, 0));
        detailRow.setOpaque(false);
        repCarDetailLabel = new JLabel();
        repCarDetailLabel.setFont(font(Font.PLAIN, 13));
        repCarDetailLabel.setForeground(TEXT_PRIMARY);

        repMotorDetailLabel = new JLabel();
        repMotorDetailLabel.setFont(font(Font.PLAIN, 13));
        repMotorDetailLabel.setForeground(TEXT_PRIMARY);
        repMotorDetailLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        detailRow.add(repCarDetailLabel);
        detailRow.add(repMotorDetailLabel);

        breakdownCard.add(breakdownTitle, BorderLayout.NORTH);
        breakdownCard.add(revenueBarPanel, BorderLayout.CENTER);
        breakdownCard.add(detailRow, BorderLayout.SOUTH);

        topSection.add(summaryGrid);
        topSection.add(Box.createVerticalStrut(14));
        topSection.add(breakdownCard);

        String[] columns = {"ID", "Tanggal", "Nama Pelanggan", "No. Polisi", "Jenis", "Paket Cuci", "Harga", "Status"};
        reportTableModel = createReadOnlyModel(columns);
        JTable reportTable = createStyledTable(reportTableModel);

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        RoundedPanel tableCard = new RoundedPanel(12, CARD_BG, BORDER_COLOR);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel tableTitle = new JLabel("Riwayat Transaksi Berstatus Selesai");
        tableTitle.setFont(font(Font.BOLD, 15));
        tableTitle.setForeground(TEXT_PRIMARY);

        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        body.add(topSection, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel createPageShell() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(CANVAS_BG);
        page.setBorder(new EmptyBorder(24, 26, 24, 26));
        return page;
    }

    private JPanel createPageHeader(String title, String subtitle, JComponent rightAction) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(font(Font.BOLD, 24));
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(font(Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_SECONDARY);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(subtitleLabel);

        header.add(textPanel, BorderLayout.WEST);
        if (rightAction != null) {
            header.add(rightAction, BorderLayout.EAST);
        }
        return header;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, String hint, Color accentColor) {
        RoundedPanel card = new RoundedPanel(14, CARD_BG, BORDER_COLOR);
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accentColor);
        accentBar.setPreferredSize(new Dimension(0, 4));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(font(Font.BOLD, 12));
        titleLbl.setForeground(TEXT_SECONDARY);

        valueLabel.setFont(font(Font.BOLD, 22));
        valueLabel.setForeground(TEXT_PRIMARY);

        JLabel hintLbl = new JLabel(hint);
        hintLbl.setFont(font(Font.PLAIN, 11));
        hintLbl.setForeground(TEXT_SECONDARY);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(Box.createVerticalStrut(6));
        center.add(titleLbl);
        center.add(Box.createVerticalStrut(6));
        center.add(valueLabel);
        center.add(Box.createVerticalStrut(4));
        center.add(hintLbl);

        card.add(accentBar, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(font(Font.PLAIN, 13));
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(TABLE_SELECT_BG);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(Color.WHITE);
        header.setFont(font(Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer zebraRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column
            ) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_STRIPE_BG);
                    c.setForeground(TEXT_PRIMARY);
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (column == 6) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else if (column == 0 || column == 1 || column == 3 || column == 4) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        };

        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column
            ) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(font(Font.BOLD, 12));
                String status = value == null ? "" : value.toString();
                if (!isSelected) {
                    if (STATUS_DONE.equalsIgnoreCase(status)) {
                        label.setBackground(new Color(209, 250, 229));
                        label.setForeground(new Color(4, 120, 87));
                    } else if (STATUS_WASHING.equalsIgnoreCase(status)) {
                        label.setBackground(new Color(219, 234, 254));
                        label.setForeground(new Color(29, 78, 216));
                    } else {
                        label.setBackground(new Color(254, 243, 199));
                        label.setForeground(new Color(180, 83, 9));
                    }
                }
                return label;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(i == 7 ? statusRenderer : zebraRenderer);
        }

        int[] widths = {88, 100, 175, 110, 120, 165, 110, 96};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        return table;
    }

    private void styleInputField(JTextField field) {
        field.setFont(font(Font.PLAIN, 13));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(200, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
    }

    private void prepareCreateForm(WashPackage preselectedPackage) {
        isEditMode = false;
        formTitleLabel.setText("Tambah Transaksi Baru");
        idField.setText(repository.generateNextId());
        tanggalField.setText(LocalDate.now().format(WashTransaction.DATE_FORMATTER));
        namaField.setText("");
        nopolField.setText("");
        statusCombo.setSelectedItem(STATUS_WAITING);

        suppressAutoPrice = true;
        if (preselectedPackage != null) {
            jenisCombo.setSelectedItem(preselectedPackage.vehicleType);
            updatePaketOptions(preselectedPackage.vehicleType, preselectedPackage.name);
            hargaField.setText(String.valueOf(preselectedPackage.price));
        } else {
            jenisCombo.setSelectedItem(TYPE_CAR);
            updatePaketOptions(TYPE_CAR, null);
            applyDefaultPrice();
        }
        suppressAutoPrice = false;
    }

    private void prepareEditForm(WashTransaction tx) {
        isEditMode = true;
        formTitleLabel.setText("Edit Transaksi - " + tx.getId());
        idField.setText(tx.getId());
        tanggalField.setText(tx.getTanggal().format(WashTransaction.DATE_FORMATTER));
        namaField.setText(tx.getNamaPelanggan());
        nopolField.setText(tx.getNomorPolisi());

        // Cegah listener combo box menimpa harga kustom yang sebelumnya tersimpan.
        suppressAutoPrice = true;
        jenisCombo.setSelectedItem(tx.getJenisKendaraan());
        updatePaketOptions(tx.getJenisKendaraan(), tx.getPaketCuci());
        hargaField.setText(String.valueOf(tx.getHarga()));
        statusCombo.setSelectedItem(tx.getStatus());
        suppressAutoPrice = false;
    }

    private void updatePaketOptions(String vehicleType, String selectPackage) {
        paketCombo.removeAllItems();
        boolean matched = false;
        for (WashPackage pkg : packageCatalog) {
            if (pkg.vehicleType.equals(vehicleType)) {
                paketCombo.addItem(pkg.name);
                if (selectPackage != null && selectPackage.equals(pkg.name)) {
                    matched = true;
                }
            }
        }
        if (selectPackage != null && !matched && !selectPackage.isBlank()) {
            paketCombo.addItem(selectPackage);
        }
        if (selectPackage != null && !selectPackage.isBlank()) {
            paketCombo.setSelectedItem(selectPackage);
        }
    }

    private void applyDefaultPrice() {
        String jenis = (String) jenisCombo.getSelectedItem();
        String paket = (String) paketCombo.getSelectedItem();
        Integer price = packagePriceMap.get(packageKey(jenis, paket));
        if (price != null) {
            hargaField.setText(String.valueOf(price));
        }
    }

    private void handleSaveTransaction() {
        String id = idField.getText().trim();
        String tanggalRaw = tanggalField.getText().trim();
        String nama = namaField.getText().trim();
        String nopol = nopolField.getText().trim().toUpperCase(Locale.ROOT);
        String jenis = (String) jenisCombo.getSelectedItem();
        String paket = (String) paketCombo.getSelectedItem();
        String hargaRaw = hargaField.getText().trim();
        String status = (String) statusCombo.getSelectedItem();

        if (tanggalRaw.isEmpty() || nama.isEmpty() || nopol.isEmpty() || hargaRaw.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Semua field wajib (Tanggal, Nama Pelanggan, Nomor Polisi, dan Harga) harus diisi.",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(tanggalRaw, WashTransaction.DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal tidak valid. Gunakan format YYYY-MM-DD (contoh: 2026-12-29).",
                    "Format Tanggal Salah",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int harga;
        try {
            harga = Integer.parseInt(hargaRaw);
            if (harga <= 0) {
                throw new NumberFormatException("Harga harus lebih dari 0.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Harga harus berupa angka bulat positif (contoh: 65000).",
                    "Format Harga Salah",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        WashTransaction tx = new WashTransaction(id, tanggal, nama, nopol, jenis, paket, harga, status);
        boolean success = isEditMode ? repository.update(tx) : repository.add(tx);
        if (!success) {
            JOptionPane.showMessageDialog(
                    this,
                    "Transaksi gagal disimpan. Periksa ID transaksi atau file CSV.",
                    "Gagal Menyimpan",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String actionMsg = isEditMode ? "berhasil diperbarui." : "berhasil ditambahkan.";
        JOptionPane.showMessageDialog(
                this,
                "Transaksi " + tx.getId() + " " + actionMsg,
                "Sukses",
                JOptionPane.INFORMATION_MESSAGE
        );
        showCard(CARD_LIST);
    }

    private void handleEditSelected() {
        int row = listTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih satu baris transaksi pada tabel terlebih dahulu.",
                    "Belum Ada Data Dipilih",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        String id = listTableModel.getValueAt(row, 0).toString();
        WashTransaction tx = repository.findById(id);
        if (tx == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Data transaksi tidak ditemukan.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        prepareEditForm(tx);
        showCard(CARD_FORM);
    }

    private void handleDeleteSelected() {
        int row = listTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih satu baris transaksi yang ingin dihapus.",
                    "Belum Ada Data Dipilih",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        String id = listTableModel.getValueAt(row, 0).toString();
        String nama = listTableModel.getValueAt(row, 2).toString();
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus transaksi " + id + " atas nama " + nama + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            repository.deleteById(id);
            refreshAllViews();
            JOptionPane.showMessageDialog(
                    this,
                    "Transaksi " + id + " berhasil dihapus.",
                    "Dihapus",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void refreshAllViews() {
        List<WashTransaction> all = repository.getAll();
        refreshDashboard(all);
        refreshListTable();
        refreshReport(all);
    }

    private void refreshDashboard(List<WashTransaction> all) {
        int carCount = 0;
        int motorCount = 0;
        long totalRevenue = 0;
        for (WashTransaction tx : all) {
            if (TYPE_CAR.equalsIgnoreCase(tx.getJenisKendaraan())) {
                carCount++;
            } else {
                motorCount++;
            }
            totalRevenue += tx.getHarga();
        }
        dashTotalTxLabel.setText(String.valueOf(all.size()));
        dashCarCountLabel.setText(String.valueOf(carCount));
        dashMotorCountLabel.setText(String.valueOf(motorCount));
        dashTotalRevenueLabel.setText(formatRupiah(totalRevenue));
    }

    private void refreshListTable() {
        if (listTableModel == null || searchField == null || sortCombo == null) {
            return;
        }
        List<WashTransaction> filtered = repository.searchAndSort(
                searchField.getText(),
                (String) sortCombo.getSelectedItem()
        );
        listTableModel.setRowCount(0);
        for (WashTransaction tx : filtered) {
            listTableModel.addRow(toTableRow(tx));
        }
        int total = repository.getAll().size();
        listCountLabel.setText("Menampilkan " + filtered.size() + " dari " + total + " transaksi");
    }

    private void refreshReport(List<WashTransaction> all) {
        int doneCount = 0;
        long realizedRevenue = 0;
        long inProgressRevenue = 0;
        int carDoneCount = 0;
        long carRealized = 0;
        int motorDoneCount = 0;
        long motorRealized = 0;

        reportTableModel.setRowCount(0);
        List<WashTransaction> sortedNewest = repository.searchAndSort("", TransactionRepository.SORT_TERBARU);
        for (WashTransaction tx : sortedNewest) {
            if (STATUS_DONE.equalsIgnoreCase(tx.getStatus())) {
                doneCount++;
                realizedRevenue += tx.getHarga();
                if (TYPE_CAR.equalsIgnoreCase(tx.getJenisKendaraan())) {
                    carDoneCount++;
                    carRealized += tx.getHarga();
                } else {
                    motorDoneCount++;
                    motorRealized += tx.getHarga();
                }
                reportTableModel.addRow(toTableRow(tx));
            } else {
                inProgressRevenue += tx.getHarga();
            }
        }

        repDoneCountLabel.setText(String.valueOf(doneCount));
        repRealizedLabel.setText(formatRupiah(realizedRevenue));
        repInProgressLabel.setText(formatRupiah(inProgressRevenue));

        double carPct = realizedRevenue == 0 ? 0 : (carRealized * 100.0 / realizedRevenue);
        double motorPct = realizedRevenue == 0 ? 0 : (motorRealized * 100.0 / realizedRevenue);
        repCarDetailLabel.setText(String.format(
                "CarWash: %d selesai | %s (%.1f%%)", carDoneCount, formatRupiah(carRealized), carPct
        ));
        repMotorDetailLabel.setText(String.format(
                "MotorcycleWash: %d selesai | %s (%.1f%%)", motorDoneCount, formatRupiah(motorRealized), motorPct
        ));
        revenueBarPanel.setValues(carRealized, motorRealized);
    }

    private Object[] toTableRow(WashTransaction tx) {
        return new Object[]{
                tx.getId(),
                tx.getTanggal().format(WashTransaction.DATE_FORMATTER),
                tx.getNamaPelanggan(),
                tx.getNomorPolisi(),
                tx.getJenisKendaraan(),
                tx.getPaketCuci(),
                formatRupiah(tx.getHarga()),
                tx.getStatus()
        };
    }

    private static String packageKey(String vehicleType, String packageName) {
        return vehicleType + "|" + packageName;
    }

    private static String formatRupiah(long amount) {
        return "Rp " + RUPIAH_FORMAT.format(amount);
    }

    private static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    private record WashPackage(String vehicleType, String name, int price, String description) {
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fillColor;
        private final Color borderColor;

        RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {
        private final Color normalColor;
        private final Color hoverColor;
        private final int radius;
        private boolean hovered = false;

        RoundedButton(String text, Color normalColor, Color hoverColor, Color textColor, int radius) {
            super(text);
            this.normalColor = normalColor;
            this.hoverColor = hoverColor;
            this.radius = radius;
            setFont(font(Font.BOLD, 13));
            setForeground(textColor);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setMargin(new Insets(0, 10, 0, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? hoverColor : normalColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class NavButton extends JButton {
        private boolean active = false;
        private boolean hovered = false;

        NavButton(String text) {
            super(text);
            setFont(font(Font.BOLD, 13));
            setForeground(SIDEBAR_TEXT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(10, 16, 10, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(206, 42));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : SIDEBAR_TEXT);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active || hovered) {
                g2.setColor(active ? SIDEBAR_ACTIVE : new Color(23, 35, 56));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            if (active) {
                g2.setColor(ACCENT_SKY);
                g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RevenueBarPanel extends JPanel {
        private long carValue = 0;
        private long motorValue = 0;

        RevenueBarPanel() {
            setOpaque(false);
        }

        void setValues(long carValue, long motorValue) {
            this.carValue = Math.max(0, carValue);
            this.motorValue = Math.max(0, motorValue);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            long total = carValue + motorValue;

            g2.setColor(new Color(226, 232, 240));
            g2.fillRoundRect(0, 0, w, h, 10, 10);

            if (total > 0) {
                int carWidth = (int) Math.round((carValue * (double) w) / total);
                g2.setClip(new java.awt.geom.RoundRectangle2D.Double(0, 0, w, h, 10, 10));
                g2.setColor(PRIMARY_BLUE);
                g2.fillRect(0, 0, carWidth, h);
                g2.setColor(ACCENT_EMERALD);
                g2.fillRect(carWidth, 0, w - carWidth, h);
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Tetap lanjutkan dengan default look and feel
            }
            WashManagementApp app = new WashManagementApp();
            app.setVisible(true);
        });
    }
}
