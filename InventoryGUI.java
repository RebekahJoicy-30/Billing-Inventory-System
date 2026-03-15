import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class InventoryGUI extends JFrame {

Connection conn;

public InventoryGUI() {

    setTitle("Inventory Management System");
    setSize(400,350);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    JPanel outerPanel = new JPanel(new GridBagLayout());
    JPanel panel = new JPanel();

    panel.setLayout(new GridLayout(6,1,8,8));
    panel.setPreferredSize(new Dimension(200,240));

    JButton addBtn = new JButton("Add Product");
    JButton viewBtn = new JButton("View Products");
    JButton billBtn = new JButton("Generate Bill");
    JButton restockBtn = new JButton("Restock Product");
    JButton deleteBtn = new JButton("Delete Product");
    JButton exitBtn = new JButton("Exit");

    addBtn.setBackground(Color.GREEN);
    viewBtn.setBackground(Color.CYAN);
    billBtn.setBackground(Color.ORANGE);
    restockBtn.setBackground(Color.YELLOW);
    deleteBtn.setBackground(Color.PINK);
    exitBtn.setBackground(Color.LIGHT_GRAY);

    panel.add(addBtn);
    panel.add(viewBtn);
    panel.add(billBtn);
    panel.add(restockBtn);
    panel.add(deleteBtn);
    panel.add(exitBtn);

    outerPanel.add(panel);
    add(outerPanel);

    connectDB();

    addBtn.addActionListener(e -> addProduct());
    viewBtn.addActionListener(e -> viewProducts());
    billBtn.addActionListener(e -> generateBill());
    restockBtn.addActionListener(e -> restockProduct());
    deleteBtn.addActionListener(e -> deleteProduct());
    exitBtn.addActionListener(e -> System.exit(0));

    setVisible(true);
}

void connectDB(){
    try{
        Class.forName("oracle.jdbc.driver.OracleDriver");
        conn = DriverManager.getConnection(
                "jdbc:oracle:thin:@localhost:1521:xe",
               "username",
		"password"
        );
    }catch(Exception e){
        JOptionPane.showMessageDialog(this,e.getMessage());
    }
}

void addProduct(){
    JTextField id = new JTextField();
    JTextField name = new JTextField();
    JTextField price = new JTextField();
    JTextField stock = new JTextField();

    Object[] fields = {"Product ID",id,"Product Name",name,"Price",price,"Stock",stock};

    int option = JOptionPane.showConfirmDialog(this,fields,"Add Product",JOptionPane.OK_CANCEL_OPTION);

    if(option==JOptionPane.OK_OPTION){
        try{

            int pid = Integer.parseInt(id.getText());

            PreparedStatement check = conn.prepareStatement("select * from products where product_id=?");
            check.setInt(1,pid);

            ResultSet rs = check.executeQuery();

            if(rs.next()){
                JOptionPane.showMessageDialog(this,"Product already exists");
                return;
            }

            PreparedStatement ps = conn.prepareStatement(
                    "insert into products(product_id, PRODUCT_NAME, price, stock) values(?,?,?,?)"
            );

            ps.setInt(1,pid);
            ps.setString(2,name.getText());
            ps.setDouble(3,Double.parseDouble(price.getText()));
            ps.setInt(4,Integer.parseInt(stock.getText()));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Product Added Successfully");

        }catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this,"Invalid Product ID or Price");
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }
}

void viewProducts(){

    JFrame frame = new JFrame("Products");
    frame.setSize(500,300);

    DefaultTableModel model = new DefaultTableModel();
    JTable table = new JTable(model);

    model.addColumn("ID");
    model.addColumn("Product Name");
    model.addColumn("Price");
    model.addColumn("Stock");

    try{

        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("select * from products");

        while(rs.next()){

            model.addRow(new Object[]{
                    rs.getInt("product_id"),
                    rs.getString("PRODUCT_NAME"),
                    rs.getDouble("price"),
                    rs.getInt("stock")
            });

        }

    }catch(Exception e){
        JOptionPane.showMessageDialog(this,e.getMessage());
    }

    frame.add(new JScrollPane(table));
    frame.setVisible(true);
}

void generateBill(){

    JTextField id = new JTextField();
    JTextField qty = new JTextField();

    Object[] fields = {"Product ID",id,"Quantity",qty};

    int option = JOptionPane.showConfirmDialog(this,fields,"Generate Bill",JOptionPane.OK_CANCEL_OPTION);

    if(option==JOptionPane.OK_OPTION){

        try{

            PreparedStatement ps = conn.prepareStatement(
                    "select PRODUCT_NAME, price, stock from products where product_id=?"
            );

            ps.setInt(1,Integer.parseInt(id.getText()));

            ResultSet rs = ps.executeQuery();

            if(rs.next()){

                String name = rs.getString("PRODUCT_NAME");
                double price = rs.getDouble("price");
                int stock = rs.getInt("stock");

                int q = Integer.parseInt(qty.getText());

                if(q>stock){
                    JOptionPane.showMessageDialog(this,"Insufficient Stock");
                    return;
                }

                double total = price*q;

                PreparedStatement update = conn.prepareStatement(
                        "update products set stock=stock-? where product_id=?"
                );

                update.setInt(1,q);
                update.setInt(2,Integer.parseInt(id.getText()));

                update.executeUpdate();

                JOptionPane.showMessageDialog(this,
                        "Product : "+name+
                        "\nPrice : "+price+
                        "\nQuantity : "+q+
                        "\nTotal Bill : "+total);

            }else{
                JOptionPane.showMessageDialog(this,"Product Not Found");
            }

        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }

    }
}

void restockProduct(){

    JTextField id = new JTextField();
    JTextField qty = new JTextField();

    Object[] fields = {"Product ID",id,"Add Quantity",qty};

    int option = JOptionPane.showConfirmDialog(this,fields,"Restock Product",JOptionPane.OK_CANCEL_OPTION);

    if(option==JOptionPane.OK_OPTION){

        try{

            PreparedStatement ps = conn.prepareStatement(
                    "update products set stock = stock + ? where product_id=?"
            );

            ps.setInt(1,Integer.parseInt(qty.getText()));
            ps.setInt(2,Integer.parseInt(id.getText()));

            int rows = ps.executeUpdate();

            if(rows>0)
                JOptionPane.showMessageDialog(this,"Stock Updated");
            else
                JOptionPane.showMessageDialog(this,"Product Not Found");

        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }
}

void deleteProduct(){

    JTextField id = new JTextField();

    Object[] fields = {"Product ID to Delete",id};

    int option = JOptionPane.showConfirmDialog(this,fields,"Delete Product",JOptionPane.OK_CANCEL_OPTION);

    if(option==JOptionPane.OK_OPTION){

        try{

            PreparedStatement ps = conn.prepareStatement(
                    "delete from products where product_id=?"
            );

            ps.setInt(1,Integer.parseInt(id.getText()));

            int rows = ps.executeUpdate();

            if(rows>0)
                JOptionPane.showMessageDialog(this,"Product Deleted");
            else
                JOptionPane.showMessageDialog(this,"Product Not Found");

        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }
}

public static void main(String[] args) {
    new InventoryGUI();
}

}
