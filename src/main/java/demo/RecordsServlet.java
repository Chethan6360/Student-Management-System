package demo;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.util.*;
import com.google.gson.*;
@WebServlet("/api/records")
public class RecordsServlet extends HttpServlet {
 private final Gson gson=new Gson();
 private final String[] fields={"name", "email", "course", "marks", "attendance"};
 private Connection connect() throws SQLException {
 return DriverManager.getConnection("jdbc:mysql://localhost:3306/student_management", System.getenv().getOrDefault("DB_USER","root"),System.getenv().getOrDefault("DB_PASSWORD",""));
 }
 @Override public void init() throws jakarta.servlet.ServletException {try {Class.forName("com.mysql.cj.jdbc.Driver");} catch(ClassNotFoundException e){throw new jakarta.servlet.ServletException(e);}}
 @Override protected void service(HttpServletRequest req,HttpServletResponse res) throws IOException {
 req.setCharacterEncoding("UTF-8"); res.setContentType("application/json;charset=UTF-8");
 try(Connection c=connect()) {
 String method=req.getMethod();
 if(method.equals("GET")) {
 List<Map<String,Object>> rows=new ArrayList<>();
 try(PreparedStatement s=c.prepareStatement("SELECT * FROM students ORDER BY id DESC"); ResultSet r=s.executeQuery()) {while(r.next()) {Map<String,Object> row=new LinkedHashMap<>();row.put("id",r.getInt("id"));for(String k:fields)row.put(k,r.getString(k));rows.add(row);}}
 res.getWriter().print(gson.toJson(rows)); return;
 }
 if(method.equals("DELETE")) {try(PreparedStatement s=c.prepareStatement("DELETE FROM students WHERE id=?")){s.setInt(1,Integer.parseInt(req.getParameter("id")));if(s.executeUpdate()==0){res.setStatus(404);res.getWriter().print("{\"error\":\"Record not found\"}");return;}}}
 else if(method.equals("POST")||method.equals("PUT")) {
 JsonObject obj=JsonParser.parseReader(req.getReader()).getAsJsonObject(); Map<String,String> data=new LinkedHashMap<>();
 for(String k:fields){String v=obj.has(k)&&!obj.get(k).isJsonNull()?obj.get(k).getAsString().trim():"";if(v.length()>255)throw new IllegalArgumentException("Field too long");data.put(k,v);}
 for(String k: new String[]{"name","email","course"}) if(data.get(k).isBlank()) throw new IllegalArgumentException(k+" is required");
 for(String k: new String[]{"marks","attendance"}) { double n=Double.parseDouble(data.get(k)); if(!Double.isFinite(n)||n<0||n>100) throw new IllegalArgumentException(k+" must be 0–100"); }
 boolean edit=method.equals("PUT");
 String sql=edit?"UPDATE students SET name=?, email=?, course=?, marks=?, attendance=? WHERE id=?":"INSERT INTO students (name, email, course, marks, attendance) VALUES (?, ?, ?, ?, ?)";
 try(PreparedStatement s=c.prepareStatement(sql)){int i=1;for(String k:fields)s.setString(i++,data.get(k));if(edit)s.setInt(i,Integer.parseInt(req.getParameter("id")));s.executeUpdate();}
 } else {res.setStatus(405);return;}
 res.getWriter().print("{\"ok\":true}");
 } catch(IllegalArgumentException|JsonParseException|java.time.DateTimeException e){res.setStatus(400);res.getWriter().print(gson.toJson(Map.of("error",String.valueOf(e.getMessage()))));} catch(Exception e){log("Request failed",e);res.setStatus(500);res.getWriter().print("{\"error\":\"Server error. Check Tomcat logs and database settings.\"}");}
 }
}