package com.club.servlet;

import com.club.dao.ActivityDao;
import com.club.dao.ClubDao;
import com.club.entity.Activity;
import com.club.entity.Club;
import com.club.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 活动状态切换控制器。
 * 只允许社团管理员修改自己负责社团的活动状态，状态值限定为 normal/end/cancel。
 */
@WebServlet("/manage/activity/status")
public class ActivityStatusServlet extends HttpServlet {

    private final ActivityDao activityDao = new ActivityDao();
    private final ClubDao clubDao = new ClubDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");

        HttpSession session = request.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
            return;
        }
        if (!"clubAdmin".equals(loginUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "只有社团管理员可以切换活动状态");
            return;
        }

        Club myClub = clubDao.findByAdmin(loginUser.getId());
        if (myClub == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "当前账号未绑定社团");
            return;
        }

        int activityId;
        try {
            activityId = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "活动参数不合法");
            return;
        }

        String status = request.getParameter("status");
        if (!"normal".equals(status) && !"end".equals(status) && !"cancel".equals(status)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "活动状态不合法");
            return;
        }

        Activity activity = activityDao.findById(activityId);
        if (activity == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "活动不存在");
            return;
        }
        if (activity.getClubId() == null || !activity.getClubId().equals(myClub.getId())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "只能切换本社团的活动状态");
            return;
        }

        activityDao.updateStatus(activityId, status);
        response.sendRedirect(request.getContextPath() + "/jsp/adminActivityList.jsp");
    }
}
