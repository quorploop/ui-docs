---
layout: ../../layouts/Doc.astro
title: "A first activity"
order: 2
---

# A first activity

```java
public class Main extends Activity implements RowList.Listener {
    RowList list;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        FrameLayout root = new FrameLayout(this);   // text rows place their field in it
        list = new RowList(this);
        list.setListener(this);                     // the list handles its own keys
        root.addView(list);
        setContentView(root);
        list.show(Page.of(
            Row.plain("Phone"),
            Row.of("Anna Berger").arrow(Arrow.MISSED).mark(Mark.text("19:56"))
                .label("Today at 19:56").build(),
            Row.value("Ringtone", Values.choices(0, "Cuckoo", "Bell")).build())
          .select(1).build());
    }

    @Override protected void onResume() {
        super.onResume();
        Mp02.apply(this);                           // theme, full screen, frame
    }

    @Override public void onActivate(RowList l, Row row, int index) {
        // OK on a row
    }

    @Override public boolean onBack(RowList l) {
        return false;                               // the activity closes
    }
}
```

`Mp02.apply` in `onResume` reloads the colours from the system settings, so a change in Settings shows when the
user comes back.
