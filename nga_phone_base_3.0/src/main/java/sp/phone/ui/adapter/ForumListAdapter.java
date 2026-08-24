package sp.phone.ui.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import gov.anzong.androidnga.R;
import gov.anzong.androidnga.base.util.ContextUtils;
import sp.phone.common.PhoneConfiguration;
import sp.phone.mvp.model.ForumsListModel;
import sp.phone.theme.ThemeManager;
import sp.phone.util.BoardIconLoader;

/**
 * 版块列表
 * Created by elrond on 2017/9/29.
 */

public class ForumListAdapter extends RecyclerView.Adapter<ForumListAdapter.ViewHolder> {
    private Context mContext;
    private LayoutInflater mLayoutInflater;
    private List<ForumsListModel.Forum> mList;
    private int mColor;

    public ForumListAdapter(Context context, List<ForumsListModel.Forum> list) {
        mContext = context;
        mLayoutInflater = LayoutInflater.from(mContext);
        mList = list;
        mColor = ContextUtils.getColor(ThemeManager.getInstance().getForegroundColor());
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = mLayoutInflater.inflate(R.layout.list_board_item, parent, false);
        view.setOnClickListener(mListener);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        ForumsListModel.Forum forum = mList.get(position);
        holder.name.setText(forum.getName());
        holder.itemView.setTag(forum);
        BoardIconLoader.load(mContext, holder.icon, forum.getFid(), forum.getStid(),
                forum.getIconUrls());
    }

    @Override
    public int getItemCount() {
        return mList == null ? 0 : mList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.icon_board_img)
        public ImageView icon;
        @BindView(R.id.text_board_name)
        public TextView name;
        public String fid;

        public ViewHolder(View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
            name.setTextColor(mColor);
        }
    }

    private View.OnClickListener mListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            ForumsListModel.Forum forum = (ForumsListModel.Forum) v.getTag();
            Intent intent = new Intent(mContext, PhoneConfiguration.getInstance().topicActivityClass);
            intent.putExtra("tab", "1");
            int fid = forum.getFid() != 0
                    ? forum.getFid()
                    : forum.getStid() == 0 ? forum.getId() : 0;
            intent.putExtra("fid", fid);
            intent.putExtra("board_name", forum.getName());
            intent.putExtra("stid", forum.getStid());
            mContext.startActivity(intent);
        }
    };
}
