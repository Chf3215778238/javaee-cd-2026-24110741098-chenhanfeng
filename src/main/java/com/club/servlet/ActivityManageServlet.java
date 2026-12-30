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
import java.text.SimpleDateFormat;

@WebServlet("/manage/activity")
public class ActivityManageServlet extends HttpServlet {
    private final ActivityDao actDao = new ActivityDao();
    private final ClubDao clubDao = new ClubDao();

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
        if (!"clubAdmin".equals(loginUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "只有社团管理员可以维护活动");
            return;
        }
        Club myClub = clubDao.findByAdmin(loginUser.getId());
        if (myClub == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "当前账号未绑定社团");
            return;
        }
        String ctx = request.getContextPath();
        String action = request.getParameter("action");

        // 删除
        if ("delete".equals(action)) {
            int id;
            try {
                id = Integer.parseInt(request.getParameter("id"));
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "活动参数不合法");
                return;
            }
            Activity existing = actDao.findById(id);
            if (existing == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "活动不存在");
                return;
            }
            if (existing.getClubId() == null || !existing.getClubId().equals(myClub.getId())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "只能删除本社团的活动");
                return;
            }
            actDao.delete(id);
            response.sendRedirect(ctx + "/jsp/adminActivityList.jsp");
            return;
        }

        // 新增或修改
        String idParam = request.getParameter("id");
        String title = request.getParameter("title");
        String content = request.getParameter("content");
        String startTime = request.getParameter("startTime");
        String endTime = request.getParameter("endTime");
        String signStart = request.getParameter("signStart");
        String signEnd = request.getParameter("signEnd");
        String maxNum = request.getParameter("maxNum");
        String tag = request.getParameter("tag");
        String points = request.getParameter("points");

        if (title == null || startTime == null || endTime == null || signStart == null || signEnd == null) {
            response.sendRedirect(ctx + "/jsp/adminActivityList.jsp");
            return;
        }

        Activity existing = null;
        int editId = -1;
        if (idParam != null && !idParam.isEmpty()) {
            try {
                editId = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "活动参数不合法");
                return;
            }
            existing = actDao.findById(editId);
            if (existing == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "活动不存在");
                return;
            }
            if (existing.getClubId() == null || !existing.getClubId().equals(myClub.getId())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "只能修改本社团的活动");
                return;
            }
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
            Activity act = new Activity();
            act.setId(existing == null ? null : editId);
            act.setTitle(title);
            act.setContent(content);
            act.setTag(tag == null || tag.trim().isEmpty() ? "综合" : tag.trim());
            act.setPoints(points == null || points.trim().isEmpty() ? 0 : Integer.parseInt(points.trim()));
            // clubId 不接受表单任意指定，始终使用当前管理员负责的社团。
            act.setClubId(myClub.getId());
            act.setStartTime(sdf.parse(startTime));
            act.setEndTime(sdf.parse(endTime));
            act.setSignStart(sdf.parse(signStart));
            act.setSignEnd(sdf.parse(signEnd));
            act.setMaxNum(maxNum == null || maxNum.isEmpty() ? 0 : Integer.parseInt(maxNum));

            if (existing != null) {
                actDao.update(act);
            } else {
                actDao.insert(act);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(ctx + "/jsp/adminActivityList.jsp");
    }
}
