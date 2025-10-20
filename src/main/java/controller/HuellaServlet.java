package controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HuellaCarbonoService;
	
@WebServlet(name = "HuellaServlet", urlPatterns = {"/huella"})	
	public class HuellaServlet extends HttpServlet {

	    private final HuellaCarbonoService service = new HuellaCarbonoService();

	    @Override
	    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
	        // Leer parámetros
	        String transporte = req.getParameter("transporte");
	        String kmDiariosStr = req.getParameter("kmDiarios");
	        String diasSemStr = req.getParameter("diasSem");
	        String operacion = req.getParameter("operacion");

	        // Validar
	        String error = null;
	        if (transporte == null || !(transporte.equals("COCHE") || transporte.equals("AUTOBUS")
	                || transporte.equals("TREN") || transporte.equals("BICI") || transporte.equals("PIE"))) {
	            error = "Transporte no válido";
	        }
	        double kmDiarios = 0;
	        int diasSem = 0;
	        if (error == null) {
	            try {
	                kmDiarios = Double.parseDouble(kmDiariosStr);
	                if (kmDiarios <= 0) error = "kmDiarios debe ser > 0";
	            } catch (Exception e) {
	                error = "kmDiarios inválido";
	            }
	        }
	        if (error == null) {
	            try {
	                diasSem = Integer.parseInt(diasSemStr);
	                if (diasSem < 1 || diasSem > 7) error = "diasSem debe estar entre 1 y 7";
	            } catch (Exception e) {
	                error = "diasSem inválido";
	            }
	        }
	        if (error == null) {
	            if (operacion == null || !(operacion.equals("CALC_SEMANAL") || operacion.equals("CLASIFICAR_IMPACTO")
	                    || operacion.equals("PROPONER_COMPENSACION"))) {
	                error = "Operación no válida";
	            }
	        }

	        String context = req.getContextPath();

	        if (error != null) {
	            String q = "error=" + URLEncoder.encode(error, StandardCharsets.UTF_8);
	            resp.sendRedirect(context + "/huella?" + q);
	            return;
	        }

	        // Todo ok: calcular según operación y redirigir con parámetros
	        double kgSem = service.calcularSemanal(transporte, kmDiarios, diasSem);

	        String redirectUrl = context + "/huella?op=" + URLEncoder.encode(operacion, StandardCharsets.UTF_8);

	        // Incluimos según operación
	        if ("CALC_SEMANAL".equals(operacion)) {
	            redirectUrl += "&kg=" + URLEncoder.encode(String.format("%.2f", kgSem), StandardCharsets.UTF_8);
	        } else if ("CLASIFICAR_IMPACTO".equals(operacion)) {
	            String impacto = service.clasificarImpacto(kgSem);
	            redirectUrl += "&kg=" + URLEncoder.encode(String.format("%.2f", kgSem), StandardCharsets.UTF_8)
	                    + "&impacto=" + URLEncoder.encode(impacto, StandardCharsets.UTF_8);
	        } else if ("PROPONER_COMPENSACION".equals(operacion)) {
	            String comp = service.proponerCompensacion(kgSem);
	            redirectUrl += "&kg=" + URLEncoder.encode(String.format("%.2f", kgSem), StandardCharsets.UTF_8)
	                    + "&comp=" + URLEncoder.encode(comp, StandardCharsets.UTF_8);
	        }

	        resp.sendRedirect(redirectUrl);
	    }

	    @Override
	    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
	        // No calcular aquí: sólo copiar parámetros a atributos y forward a JSP
	        String error = req.getParameter("error");
	        String op = req.getParameter("op");
	        String kg = req.getParameter("kg");
	        String impacto = req.getParameter("impacto");
	        String comp = req.getParameter("comp");

	        if (error != null) req.setAttribute("error", error);
	        if (op != null) req.setAttribute("op", op);
	        if (kg != null) req.setAttribute("kg", kg);
	        if (impacto != null) req.setAttribute("impacto", impacto);
	        if (comp != null) req.setAttribute("comp", comp);

	        // forward a la vista (ubicada en WEB-INF/views/huella.jsp)
	        req.getRequestDispatcher("/WEB-INF/views/huella.jsp").forward(req, resp);
	    }
}
