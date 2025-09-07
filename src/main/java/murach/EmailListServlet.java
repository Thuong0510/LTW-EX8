package murach;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/emailList")
public class EmailListServlet extends HttpServlet {

    // Lưu 2 người dùng đầu tiên của toàn ứng dụng (không theo session)
    private String firstUser  = null;
    private String secondUser = null;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) action = "join";

        String url = "/index.jsp";

        if ("join".equals(action)) {
            url = "/index.jsp";

        } else if ("add".equals(action)) {
            // ----- Lấy form -----
            String firstName = request.getParameter("firstName");
            String lastName  = request.getParameter("lastName");
            String email     = request.getParameter("email");

            String heardFrom = request.getParameter("heardFrom");
            String heardOther = request.getParameter("heardOther");
            boolean wantsUpdates = "yes".equals(request.getParameter("wantsUpdates"));

            // ----- Model đơn giản -----
            User user = new User(firstName, lastName, email);
            request.setAttribute("user", user);

            // heardFrom hiển thị đẹp
            String heardFromDisplay = heardFrom;
            if ("Other".equals(heardFrom) && heardOther != null && !heardOther.isBlank()) {
                heardFromDisplay += " — " + heardOther.trim();
            }
            request.setAttribute("heardFromDisplay", heardFromDisplay);
            request.setAttribute("wantsUpdates", wantsUpdates);

            // ----- Extra (Exercise 8-1) -----
            // Ngày dd/MM/yyyy
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            request.setAttribute("currentDate", LocalDate.now().format(fmt));

            // Giữ NGUYÊN 2 người dùng đầu tiên (toàn app)
            String fullInfo = firstName + " " + lastName + " (" + email + ")";
            synchronized (this) {
                if (firstUser == null) {
                    firstUser = fullInfo;
                } else if (secondUser == null) {
                    secondUser = fullInfo;
                }
                // nếu cả 2 đã có rồi thì giữ nguyên, không thay đổi
            }
            request.setAttribute("firstUser",  firstUser  != null ? firstUser  : "—");
            request.setAttribute("secondUser", secondUser != null ? secondUser : "—");

            request.setAttribute("customerService", "customersv@murach.com");

            url = "/thanks.jsp";
        }

        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}
