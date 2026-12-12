"""
Build the views from aggregated.csv
- a 5 fanel figure, one subplot per graph type, all 3 figures with log-y
- heap only (binary vs fibonacci) zoomed comparison with the same layout
"""

import os 
import matplotlib.pyplot as plt
from matplotlib.figure import Figure
import pandas as pd

# setting a fixed path as compared to th efile this is in currently. 
AGGREGATED_PATH = os.path.join (os.path.dirname(__file__),"aggregated.csv")
FIGURES_DIR = os.path.join(os.path.dirname(__file__), "figures")
GRAPH_TYPES = ["sparse", "moderate", "dense", "complete", "worstCase"]

# fixed colors, each showing different implementations. 
FRINGE_COLORS = {
    "UnorderedList": "#2a78d6",     
    "BinaryHeap": "#eb6834", 
    "FibonacciHeap": "#1baf7a"
}

# other fixed colors
CHART_SURFACE = "#fcfcfb"
GRIDLINE_COLOR = "#e1e0d9"
AXIS_COLOR = "#c3c2b7"
MUTED_TEXT = "#898781"
PRIMARY_TEXT = "#0b0b0b"


# load the csv. Also validate for errors in loading and parsing the file. 
def load_aggregated () -> pd.DataFrame: 
    if not os.path.exists(AGGREGATED_PATH):
        raise FileNotFoundError (f"{AGGREGATED_PATH} not found. check for file, or run aggregate.py")

    df = pd.read_csv(AGGREGATED_PATH)

    # one row per (graph type, V, fringe): (5, 13,3): 195
    expected_rows = 5 * 13 * 3
    if len(df) != expected_rows:
        raise ValueError(f"expected {expected_rows} rows in {AGGREGATED_PATH}, but got {len(df)}")

    unexpected_types = set(df["graphType"]) - set(GRAPH_TYPES)
    if unexpected_types: 
        raise ValueError(f"Unexpected graphType values: {unexpected_types}")

    return df

"""
Draw a subplot: mean_time_ms vs V for each of the fringe, log-y.
"""

def plot_fringe_lines (ax, df_graph: pd.DataFrame, fringes: list[str]) -> None :
    # iterate using fringe_colors for  afixed draw order
    for fringe, color in FRINGE_COLORS.items():
        if fringe not in fringes:
            continue

        sub = df_graph[ df_graph["fringe"] == fringe  ].sort_values("V")
        ax.plot (
            sub["V"], sub["mean_time_ms"],
            color=color, linewidth=2, marker="o", markersize=4,
            label=fringe,
        )

        # for low V findings in between the axis. 
        ax.fill_between(
            sub["V"], sub["min_time_ns"] / 1e6, sub["max_time_ns"] / 1e6, color=color, alpha=0.15, linewidth=0,
        )

    ax.set_yscale("log")
    ax.set_facecolor(CHART_SURFACE)
    ax.grid(True, color=GRIDLINE_COLOR, linewidth=0.8)
    ax.tick_params(colors=MUTED_TEXT)
    
    for spine in ax.spines.values(): 
        spine.set_color(AXIS_COLOR)

"""
5-panel figure: one subplot per graph type, all 3 fringes, log-y
"""
def build_main_figure (df: pd.DataFrame) -> Figure:
    fig, axes = plt.subplots(2, 3, figsize=(15,9))
    axes = axes.flatten()

    all_fringes = list (FRINGE_COLORS.keys())

    for ax, graph_type in zip(axes, GRAPH_TYPES):
        df_graph = df[ df["graphType"] == graph_type]
        plot_fringe_lines(ax, df_graph, all_fringes)
        ax.set_title(graph_type, color=PRIMARY_TEXT)
        ax.set_xlabel("V", color=MUTED_TEXT)
        ax.set_ylabel("mean time (ms, log scale)", color=MUTED_TEXT)

    # since this is a 2x3 plot, giving us 6 graphs, but we have five. so hidding the unused 6th one
    axes[-1].axis("off")

    # one shared legend instead of repeated labels. fixed fringe_colors makes this easier for others
    handles, labels = axes[0].get_legend_handles_labels()
    fig.legend(handles, labels, loc="lower right", bbox_to_anchor=(0.98, 0.08))

    fig.patch.set_facecolor(CHART_SURFACE)
    fig.suptitle("Dijkstra Fringe Comparison: runtime vs V by the graph type", color=PRIMARY_TEXT)
    fig.tight_layout(rect=(0, 0, 1, 0.96))
    return fig

"""
Using the same 5 panel layout, but this time only for binary vs fibonacci heap
This is teh comparison that the research is actually about, without unordered List's O(V^2) line dominating the scale
"""
def build_heap_only_figure (df: pd.DataFrame) -> Figure: 
    fig, axes = plt.subplots (2, 3, figsize=(15,9))
    axes = axes.flatten()

    heap_fringes = ["BinaryHeap", "FibonacciHeap"]

    for ax, graph_type in zip(axes, GRAPH_TYPES):
        df_graph = df[df["graphType"] == graph_type]
        plot_fringe_lines(ax, df_graph, heap_fringes)
        ax.set_title(graph_type, color=PRIMARY_TEXT)
        ax.set_xlabel("V", color=MUTED_TEXT)
        ax.set_ylabel("mean time (ms, log scale)", color=MUTED_TEXT)

    # removing the extra one graph here as well
    axes[-1].axis("off")

    handles, labels = axes[0].get_legend_handles_labels()
    fig.legend(handles, labels, loc="lower right", bbox_to_anchor=(0.98, 0.08))

    fig.patch.set_facecolor(CHART_SURFACE)
    fig.suptitle("Binary vs Fibonacci Heap: runtime vs V by the graph type", color=PRIMARY_TEXT)
    fig.tight_layout(rect=(0, 0, 1, 0.96))
    return fig


def main() -> None: 
    df = load_aggregated()

    os.makedirs(FIGURES_DIR, exist_ok=True)

    main_fig = build_main_figure(df)
    main_path = os.path.join(FIGURES_DIR, "all_fringes.png")
    main_fig.savefig(main_path, dpi=150)
    print(f"wrote {main_path}")

    heap_fig = build_heap_only_figure(df)
    heap_path = os.path.join(FIGURES_DIR, "heap_only.png")
    heap_fig.savefig(heap_path, dpi=150)
    print(f"wrote {heap_path}")

    plt.show()


if __name__ == "__main__":
    main()
