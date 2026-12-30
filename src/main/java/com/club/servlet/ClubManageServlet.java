package com.club.servlet;

import com.club.dao.ClubDao;
import com.club.dao.UserDao;
import com.club.entity.Club;
import com.club.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/manage/club")
public class ClubManageServlet extends HttpServlet {
    private final ClubDao clubDao = new ClubDao();
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setContentType("text/html;charset=utf-8");

        HttpSession session = request.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
            return;
        }
        if (!"superAdmin".equals(loginUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "只有超级管理员可以维护社团");
            return;
        }
        String ctx = request.getContextPath();
        String action = request.getParameter("action");

        // 删除社团
        if ("delete".equals(action)) {
            int id;
            try {
                id = Integer.parseInt(request.getParameter("id"));
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "社团参数不合法");
                return;
            }
            clubDao.delete(id);
            response.sendRedirect(ctx + "/jsp/adminClubList.jsp");
            return;
        }

        // 新增/修改
        String idParam = request.getParameter("id");
        String clubName = request.getParameter("clubName");
        String intro = request.getParameter("intro");
        String adminId = request.getParameter("adminId");

        if (clubName == null || clubName.isEmpty() || adminId == null || adminId.isEmpty()) {
            response.sendRedirect(ctx + "/jsp/adminClubList.jsp");
            return;
        }

        int adminIdValue;
        try {
            adminIdValue = Integer.parseInt(adminId);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "社团负责人参数不合法");
            return;
        }
        List<User> clubAdmins = userDao.listClubAdmins();
        boolean validAdmin = false;
        for (User admin : clubAdmins) {
            if (admin.getId() != null && admin.getId() == adminIdValue) {
                validAdmin = true;
                break;
            }
        }
        if (!validAdmin) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "社团负责人必须是已有的社团管理员账号");
            return;
        }

        Club club = new Club();
        club.setClubName(clubName);
        club.setIntro(intro);
        club.setAdminId(adminIdValue);

        if (idParam != null && !idParam.isEmpty()) {
            try {
                club.setId(Integer.parseInt(idParam));
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "社团参数不合法");
                return;
            }
            clubDao.update(club);
        } else {
            clubDao.insert(club);
        }
        response.sendRedirect(ctx + "/jsp/adminClubList.jsp");
    }
}
