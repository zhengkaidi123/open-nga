package sp.phone.mvp.model;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.ArrayList;

import sp.phone.util.BoardIconResolver;

/**
 * 获取版块列表
 * Created by elrond on 2017/9/29.
 */

public class ForumsListModel {
    public int code;
    public String msg;
    public ArrayList<Result> result;

    @JSONField(name = "forum_icon_list")
    private ForumIconList forumIconList;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public ArrayList<Result> getResult() {
        return result;
    }

    public void setResult(ArrayList<Result> result) {
        this.result = result;
    }

    public ForumIconList getForumIconList() {
        return forumIconList;
    }

    public void setForumIconList(ForumIconList forumIconList) {
        this.forumIconList = forumIconList;
    }

    public void resolveForumIcons() {
        BoardIconResolver.IconIndex iconIndex = forumIconList == null
                ? null
                : BoardIconResolver.createIndex(
                        forumIconList.f,
                        forumIconList.s,
                        forumIconList.fPxLarge,
                        forumIconList.fSuffixLarge,
                        forumIconList.sPxLarge,
                        forumIconList.sSuffixLarge,
                        forumIconList.fPxSmall,
                        forumIconList.fSuffixSmall,
                        forumIconList.sPxSmall,
                        forumIconList.sSuffixSmall);
        if (result == null) {
            return;
        }
        for (Result category : result) {
            if (category.groups == null) {
                continue;
            }
            for (Group group : category.groups) {
                if (group.forums == null) {
                    continue;
                }
                for (Forum forum : group.forums) {
                    int fid = forum.fid != 0
                            ? forum.fid
                            : forum.stid == 0 ? forum.id : 0;
                    forum.fid = fid;
                    forum.iconUrls = BoardIconResolver.resolveOfficialIconUrls(
                            fid, forum.stid, iconIndex);
                }
            }
        }
    }

    public static class ForumIconList {
        private String f;
        private String s;

        @JSONField(name = "f_px_l")
        private String fPxLarge;

        @JSONField(name = "f_sx_l")
        private String fSuffixLarge;

        @JSONField(name = "s_px_l")
        private String sPxLarge;

        @JSONField(name = "s_sx_l")
        private String sSuffixLarge;

        @JSONField(name = "f_px_s")
        private String fPxSmall;

        @JSONField(name = "f_sx_s")
        private String fSuffixSmall;

        @JSONField(name = "s_px_s")
        private String sPxSmall;

        @JSONField(name = "s_sx_s")
        private String sSuffixSmall;

        public String getF() {
            return f;
        }

        public void setF(String f) {
            this.f = f;
        }

        public String getS() {
            return s;
        }

        public void setS(String s) {
            this.s = s;
        }

        public String getFPxLarge() {
            return fPxLarge;
        }

        @JSONField(name = "f_px_l")
        public void setFPxLarge(String fPxLarge) {
            this.fPxLarge = fPxLarge;
        }

        public String getFSuffixLarge() {
            return fSuffixLarge;
        }

        @JSONField(name = "f_sx_l")
        public void setFSuffixLarge(String fSuffixLarge) {
            this.fSuffixLarge = fSuffixLarge;
        }

        public String getSPxLarge() {
            return sPxLarge;
        }

        @JSONField(name = "s_px_l")
        public void setSPxLarge(String sPxLarge) {
            this.sPxLarge = sPxLarge;
        }

        public String getSSuffixLarge() {
            return sSuffixLarge;
        }

        @JSONField(name = "s_sx_l")
        public void setSSuffixLarge(String sSuffixLarge) {
            this.sSuffixLarge = sSuffixLarge;
        }

        public String getFPxSmall() {
            return fPxSmall;
        }

        public void setFPxSmall(String fPxSmall) {
            this.fPxSmall = fPxSmall;
        }

        public String getFSuffixSmall() {
            return fSuffixSmall;
        }

        public void setFSuffixSmall(String fSuffixSmall) {
            this.fSuffixSmall = fSuffixSmall;
        }

        public String getSPxSmall() {
            return sPxSmall;
        }

        public void setSPxSmall(String sPxSmall) {
            this.sPxSmall = sPxSmall;
        }

        public String getSSuffixSmall() {
            return sSuffixSmall;
        }

        public void setSSuffixSmall(String sSuffixSmall) {
            this.sSuffixSmall = sSuffixSmall;
        }
    }

    public static class Result {
        public String id;
        public String name;
        public ArrayList<Group> groups;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public ArrayList<Group> getGroups() {
            return groups;
        }

        public void setGroups(ArrayList<Group> groups) {
            this.groups = groups;
        }
    }

    public static class Group {
        public String id;
        public String name;
        public ArrayList<Forum> forums;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public ArrayList<Forum> getForums() {
            return forums;
        }

        public void setForums(ArrayList<Forum> forums) {
            this.forums = forums;
        }
    }

    public static class Forum {
        public int id;
        public int fid;
        public String name;

        public int stid;

        private transient BoardIconResolver.IconUrls iconUrls =
                BoardIconResolver.IconUrls.empty();

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getFid() {
            return fid;
        }

        public void setFid(int fid) {
            this.fid = fid;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getStid() {
            return stid;
        }

        public void setStid(int stid) {
            this.stid = stid;
        }

        public BoardIconResolver.IconUrls getIconUrls() {
            return iconUrls;
        }

        public void setIconUrls(BoardIconResolver.IconUrls iconUrls) {
            this.iconUrls = iconUrls == null ? BoardIconResolver.IconUrls.empty() : iconUrls;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;

            Forum forum = (Forum) o;

            if (id != forum.id) return false;
            return name != null ? name.equals(forum.name) : forum.name == null;

        }

        @Override
        public int hashCode() {
            int result = id;
            result = 31 * result + (name != null ? name.hashCode() : 0);
            return result;
        }
    }
}
