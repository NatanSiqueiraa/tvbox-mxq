package io.github.natansiqueiraa.tvboxmxq.settings;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.List;

import io.github.natansiqueiraa.tvboxmxq.R;
import io.github.natansiqueiraa.tvboxmxq.ui.TvActivity;
import io.github.natansiqueiraa.tvboxmxq.ui.Ui;

/** Base das telas em lista: cada uma só informa o título e as linhas. */
abstract class ListScreenActivity extends TvActivity {

    static final class Row {
        final String title;
        final String description;
        final Runnable action;

        /** @param action o que fazer no clique, ou null para uma linha só de leitura */
        Row(String title, String description, Runnable action) {
            this.title = title;
            this.description = description;
            this.action = action;
        }
    }

    private ArrayAdapter<Row> adapter;

    abstract int titleText();

    /** Layout de cada linha. Precisa ter row_title e row_description. */
    int rowLayout() {
        return R.layout.item_row;
    }

    /** Chamado toda vez que a tela aparece, para os textos refletirem o estado atual. */
    abstract List<Row> rows();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_list);
        Ui.fadeIn(findViewById(R.id.content));
        ((TextView) findViewById(R.id.title)).setText(titleText());

        adapter = new ArrayAdapter<Row>(this, rowLayout()) {
            @Override
            public View getView(int position, View recycled, ViewGroup parent) {
                View view = recycled;
                if (view == null) {
                    view = getLayoutInflater().inflate(rowLayout(), parent, false);
                    Ui.highlightOnHover(view);
                }
                Row row = getItem(position);
                ((TextView) view.findViewById(R.id.row_title)).setText(row.title);
                ((TextView) view.findViewById(R.id.row_description)).setText(row.description);
                return view;
            }
        };
        ListView list = findViewById(R.id.list);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Runnable action = adapter.getItem(position).action;
            if (action != null) {
                action.run();
            }
        });
        list.requestFocus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.setNotifyOnChange(false);
        adapter.clear();
        adapter.addAll(rows());
        adapter.notifyDataSetChanged();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
