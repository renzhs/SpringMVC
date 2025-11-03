package com.cenyol.mybatisplus;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.generator.AutoGenerator;
import com.baomidou.mybatisplus.generator.InjectionConfig;
import com.baomidou.mybatisplus.generator.config.*;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@Slf4j
public class CodeGeneratorGUI extends JFrame {
    private final static String AUTHOR = "Cenyol";
    private final static String BASE_PACKAGE = "com.cenyol.mybatisplus";
    private final static String APP_PROPERTY = "application.properties";

    // 数据库连接配置
    private JTextField txtDbUrl;
    private JTextField txtDbUsername;
    private JPasswordField txtDbPassword;
    private JTextField txtDbDriver;
    private JButton btnTestConnection;

    // 表配置
    private JTextField txtModuleName;
    private JComboBox<String> cmbTables;
    private JButton btnLoadTables;
    private JTable tblFields;
    private DefaultTableModel tblFieldsModel;

    // 生成配置
    private JTextField txtOutputDir;
    private JCheckBox chkGenerateController;
    private JCheckBox chkGenerateService;
    private JCheckBox chkGenerateMapper;
    private JCheckBox chkGenerateEntity;
    private JCheckBox chkGenerateFrontend;
    private JCheckBox chkUseLombok;
    private JCheckBox chkRestController;

    // 操作按钮
    private JButton btnGenerateCode;
    private JButton btnClear;

    public CodeGeneratorGUI() {
        initUI();
        loadDefaultConfig();
    }

    private void initUI() {
        setTitle("MyBatis Plus 代码生成器");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 创建主面板
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 数据库连接配置区域
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(new JLabel("数据库连接配置"), gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        mainPanel.add(new JLabel("数据库URL:"), gbc);
        gbc.gridx = 1;
        txtDbUrl = new JTextField(30);
        mainPanel.add(txtDbUrl, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(new JLabel("用户名:"), gbc);
        gbc.gridx = 1;
        txtDbUsername = new JTextField(30);
        mainPanel.add(txtDbUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(new JLabel("密码:"), gbc);
        gbc.gridx = 1;
        txtDbPassword = new JPasswordField(30);
        mainPanel.add(txtDbPassword, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(new JLabel("驱动类:"), gbc);
        gbc.gridx = 1;
        txtDbDriver = new JTextField(30);
        mainPanel.add(txtDbDriver, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        btnTestConnection = new JButton("测试连接");
        btnTestConnection.addActionListener(e -> testDatabaseConnection());
        mainPanel.add(btnTestConnection, gbc);

        // 表配置区域
        gbc.gridy++;
        mainPanel.add(new JLabel("表配置"), gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        mainPanel.add(new JLabel("模块名:"), gbc);
        gbc.gridx = 1;
        txtModuleName = new JTextField(30);
        mainPanel.add(txtModuleName, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(new JLabel("选择表:"), gbc);
        gbc.gridx = 1;
        cmbTables = new JComboBox<>();
        cmbTables.addActionListener(e -> loadTableFields());
        mainPanel.add(cmbTables, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        btnLoadTables = new JButton("加载表");
        btnLoadTables.addActionListener(e -> loadTables());
        mainPanel.add(btnLoadTables, gbc);

        // 字段配置区域
        gbc.gridy++;
        mainPanel.add(new JLabel("字段配置"), gbc);

        gbc.gridy++;
        String[] columnNames = {"字段名", "属性名", "类型", "是否主键", "是否可为空"};
        tblFieldsModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1; // 只有属性名可编辑
            }
        };
        tblFields = new JTable(tblFieldsModel);
        JScrollPane scrollPane = new JScrollPane(tblFields);
        scrollPane.setPreferredSize(new Dimension(750, 150));
        mainPanel.add(scrollPane, gbc);

        // 生成配置区域
        gbc.gridy++;
        mainPanel.add(new JLabel("生成配置"), gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        mainPanel.add(new JLabel("输出路径:"), gbc);
        gbc.gridx = 1;
        txtOutputDir = new JTextField(30);
        mainPanel.add(txtOutputDir, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        chkGenerateController = new JCheckBox("生成Controller");
        chkGenerateController.setSelected(true);
        mainPanel.add(chkGenerateController, gbc);

        gbc.gridx = 1;
        chkGenerateService = new JCheckBox("生成Service");
        chkGenerateService.setSelected(true);
        mainPanel.add(chkGenerateService, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        chkGenerateMapper = new JCheckBox("生成Mapper");
        chkGenerateMapper.setSelected(true);
        mainPanel.add(chkGenerateMapper, gbc);

        gbc.gridx = 1;
        chkGenerateEntity = new JCheckBox("生成Entity");
        chkGenerateEntity.setSelected(true);
        mainPanel.add(chkGenerateEntity, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        chkGenerateFrontend = new JCheckBox("生成前端页面");
        chkGenerateFrontend.setSelected(true);
        mainPanel.add(chkGenerateFrontend, gbc);

        gbc.gridx = 1;
        gbc.gridy++;
        chkUseLombok = new JCheckBox("使用Lombok");
        chkUseLombok.setSelected(true);
        mainPanel.add(chkUseLombok, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        chkRestController = new JCheckBox("Rest Controller风格");
        chkRestController.setSelected(true);
        mainPanel.add(chkRestController, gbc);

        // 操作按钮区域
        gbc.gridy++;
        gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnGenerateCode = new JButton("生成代码");
        btnGenerateCode.addActionListener(e -> generateCode());
        btnGenerateCode.setPreferredSize(new Dimension(100, 30));
        btnPanel.add(btnGenerateCode);

        btnClear = new JButton("清空");
        btnClear.addActionListener(e -> clearForm());
        btnClear.setPreferredSize(new Dimension(100, 30));
        btnPanel.add(btnClear);

        mainPanel.add(btnPanel, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void loadDefaultConfig() {
        String resourcePath = System.getProperty("user.dir") + "/src/main/resources/" + APP_PROPERTY;
        try {
            InputStream inStream = new FileInputStream(new File(resourcePath));
            Properties prop = new Properties();
            prop.load(inStream);

            txtDbUrl.setText(prop.getProperty("spring.datasource.url", "jdbc:mysql://localhost:3306/test?useUnicode=true&useSSL=false&characterEncoding=utf8"));
            txtDbUsername.setText(prop.getProperty("spring.datasource.username", "root"));
            txtDbPassword.setText(prop.getProperty("spring.datasource.password", "123456"));
            txtDbDriver.setText(prop.getProperty("spring.datasource.driver-class-name", "com.mysql.jdbc.Driver"));

        } catch (IOException e) {
            log.warn("无法加载配置文件，使用默认值");
            txtDbUrl.setText("jdbc:mysql://localhost:3306/test?useUnicode=true&useSSL=false&characterEncoding=utf8");
            txtDbUsername.setText("root");
            txtDbPassword.setText("123456");
            txtDbDriver.setText("com.mysql.jdbc.Driver");
        }

        txtOutputDir.setText(System.getProperty("user.dir") + "/src/main/java");
    }

    private void testDatabaseConnection() {
        String url = txtDbUrl.getText();
        String username = txtDbUsername.getText();
        String password = new String(txtDbPassword.getPassword());
        String driver = txtDbDriver.getText();

        if (StringUtils.isEmpty(url) || StringUtils.isEmpty(username) || StringUtils.isEmpty(driver)) {
            JOptionPane.showMessageDialog(this, "请填写完整的数据库连接信息", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Class.forName(driver);
            Connection conn = DriverManager.getConnection(url, username, password);
            JOptionPane.showMessageDialog(this, "数据库连接成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            conn.close();
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, "数据库驱动类未找到: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "数据库连接失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTables() {
        String url = txtDbUrl.getText();
        String username = txtDbUsername.getText();
        String password = new String(txtDbPassword.getPassword());
        String driver = txtDbDriver.getText();

        if (StringUtils.isEmpty(url) || StringUtils.isEmpty(username) || StringUtils.isEmpty(driver)) {
            JOptionPane.showMessageDialog(this, "请填写完整的数据库连接信息", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Class.forName(driver);
            Connection conn = DriverManager.getConnection(url, username, password);
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet rs = metaData.getTables(null, null, null, new String[]{"TABLE"});

            cmbTables.removeAllItems();
            while (rs.next()) {
                cmbTables.addItem(rs.getString("TABLE_NAME"));
            }

            JOptionPane.showMessageDialog(this, "表加载成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载表失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTableFields() {
        String tableName = (String) cmbTables.getSelectedItem();
        if (tableName == null) {
            return;
        }

        String url = txtDbUrl.getText();
        String username = txtDbUsername.getText();
        String password = new String(txtDbPassword.getPassword());
        String driver = txtDbDriver.getText();

        try {
            Class.forName(driver);
            Connection conn = DriverManager.getConnection(url, username, password);
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet rs = metaData.getColumns(null, null, tableName, null);

            tblFieldsModel.setRowCount(0);
            while (rs.next()) {
                String columnName = rs.getString("COLUMN_NAME");
                String propertyName = underlineToCamel(columnName);
                String typeName = rs.getString("TYPE_NAME");
                String isPrimaryKey = rs.getString("COLUMN_KEY") != null && rs.getString("COLUMN_KEY").equals("PRI") ? "是" : "否";
                String isNullable = rs.getString("IS_NULLABLE").equals("YES") ? "是" : "否";

                tblFieldsModel.addRow(new Object[]{columnName, propertyName, typeName, isPrimaryKey, isNullable});
            }

            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载字段失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String underlineToCamel(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }

        StringBuilder sb = new StringBuilder();
        boolean nextUpperCase = false;
        for (char c : str.toCharArray()) {
            if (c == '_') {
                nextUpperCase = true;
            } else {
                if (nextUpperCase) {
                    sb.append(Character.toUpperCase(c));
                    nextUpperCase = false;
                } else {
                    sb.append(Character.toLowerCase(c));
                }
            }
        }
        return sb.toString();
    }

    /**
     * 添加前端页面生成配置
     */
    private void addFrontendGenerationConfig(InjectionConfig cfg, PackageConfig pc) {
        // 前端页面模板
        String frontendTemplatePath = "/templates/frontend.html.ftl";
        
        // 自定义输出配置
        List<FileOutConfig> focList = cfg.getFileOutConfigList();
        if (focList == null) {
            focList = new ArrayList<>();
        }
        
        // 添加前端页面生成配置
        focList.add(new FileOutConfig(frontendTemplatePath) {
            @Override
            public String outputFile(TableInfo tableInfo) {
                // 自定义输出文件名
                String frontendPath = System.getProperty("user.dir") + "/src/main/resources/templates/";
                return frontendPath + tableInfo.getEntityName() + "List.html";
            }
        });
        
        cfg.setFileOutConfigList(focList);
    }

    private void generateCode() {
        String tableName = (String) cmbTables.getSelectedItem();
        if (tableName == null) {
            JOptionPane.showMessageDialog(this, "请选择要生成代码的表", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String moduleName = txtModuleName.getText();
        if (StringUtils.isEmpty(moduleName)) {
            JOptionPane.showMessageDialog(this, "请输入模块名", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 代码生成器
        AutoGenerator mpg = new AutoGenerator();

        // 全局配置
        GlobalConfig gc = new GlobalConfig();
        gc.setOutputDir(txtOutputDir.getText());
        gc.setAuthor(AUTHOR);
        gc.setOpen(false);
        mpg.setGlobalConfig(gc);

        // 数据源配置
        DataSourceConfig dsc = new DataSourceConfig();
        dsc.setUrl(txtDbUrl.getText());
        dsc.setDriverName(txtDbDriver.getText());
        dsc.setUsername(txtDbUsername.getText());
        dsc.setPassword(new String(txtDbPassword.getPassword()));
        mpg.setDataSource(dsc);

        // 包配置
        PackageConfig pc = new PackageConfig();
        pc.setModuleName(moduleName);
        pc.setParent(BASE_PACKAGE);
        mpg.setPackageInfo(pc);

        // 自定义配置
        InjectionConfig cfg = new InjectionConfig() {
            @Override
            public void initMap() {
                // to do nothing
            }
        };

        // 如果模板引擎是 freemarker
        String templatePath = "/templates/mapper.xml.ftl";

        // 自定义输出配置
        List<FileOutConfig> focList = new ArrayList<>();
        // 自定义配置会被优先输出
        focList.add(new FileOutConfig(templatePath) {
            @Override
            public String outputFile(TableInfo tableInfo) {
                // 自定义输出文件名 ， 如果你 Entity 设置了前后缀、此处注意 xml 的名称会跟着发生变化！！
                return System.getProperty("user.dir") + "/src/main/resources/mapper/" + pc.getModuleName()
                        + "/" + tableInfo.getEntityName() + "Mapper.xml";
            }
        });

        cfg.setFileOutConfigList(focList);
        mpg.setCfg(cfg);

        // 配置模板
        TemplateConfig templateConfig = new TemplateConfig();
        templateConfig.setXml(null);

        // 根据选择生成相应的文件
        if (!chkGenerateController.isSelected()) {
            templateConfig.setController(null);
        }
        if (!chkGenerateService.isSelected()) {
            templateConfig.setService(null);
            templateConfig.setServiceImpl(null);
        }
        if (!chkGenerateMapper.isSelected()) {
            templateConfig.setMapper(null);
        }
        if (!chkGenerateEntity.isSelected()) {
            templateConfig.setEntity(null);
        }

        mpg.setTemplate(templateConfig);

        // 添加前端页面生成配置
        if (chkGenerateFrontend.isSelected()) {
            addFrontendGenerationConfig(cfg, pc);
        }

        // 策略配置
        StrategyConfig strategy = new StrategyConfig();
        strategy.setNaming(NamingStrategy.underline_to_camel);
        strategy.setColumnNaming(NamingStrategy.underline_to_camel);
        strategy.setEntityLombokModel(chkUseLombok.isSelected());
        strategy.setRestControllerStyle(chkRestController.isSelected());
        strategy.setSuperControllerClass(BASE_PACKAGE + ".common.controller.CurdController");
        strategy.setInclude(tableName);
        strategy.setControllerMappingHyphenStyle(true);
        strategy.setTablePrefix(pc.getModuleName() + "_");
        mpg.setStrategy(strategy);
        mpg.setTemplateEngine(new FreemarkerTemplateEngine());

        // 执行代码生成
        try {
            mpg.execute();
            JOptionPane.showMessageDialog(this, "代码生成成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "代码生成失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            log.error("代码生成失败", e);
        }
    }

    private void clearForm() {
        txtDbUrl.setText("");
        txtDbUsername.setText("");
        txtDbPassword.setText("");
        txtDbDriver.setText("");
        txtModuleName.setText("");
        cmbTables.removeAllItems();
        tblFieldsModel.setRowCount(0);
        txtOutputDir.setText(System.getProperty("user.dir") + "/src/main/java");
        chkGenerateController.setSelected(true);
        chkGenerateService.setSelected(true);
        chkGenerateMapper.setSelected(true);
        chkGenerateEntity.setSelected(true);
        chkGenerateFrontend.setSelected(true);
        chkUseLombok.setSelected(true);
        chkRestController.setSelected(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CodeGeneratorGUI gui = new CodeGeneratorGUI();
            gui.setVisible(true);
        });
    }
}