package cz.vsb.fei.jat;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.Serial;

@WebServlet(urlPatterns = { "/hello/*" })
public class ServletExample extends HttpServlet {

	@Serial
  private static final long serialVersionUID = -6787199898225083657L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		try (PrintWriter pw = resp.getWriter()) {
			pw.println("<html><body>");
			pw.println("<h1>Hello world from servlet!!</h1>");

			pw.println("<p>Path info: " + req.getPathInfo() + "</p>");
			pw.println("</body></html>");
		}
	}

}
