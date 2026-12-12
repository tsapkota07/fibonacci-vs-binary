"""
Collapse 10 trials into 1 seed-level number. Then collapse 10 seed-level numbers to 1 chart ready number.

No plotting is done here. this just produces the aggregate csv before any chart can be built
"""

import glob, os
import pandas as pd

RESULTS_DIR = os.path.join (os.path.dirname(__file__), "..", "Results")
OUT_PATH = os.path.join (os.path.dirname(__file__), "aggregated.csv")

GROUP_COLS = ["graphType", "V", "fringe"]


def loadAllResults() -> pd.DataFrame:
    #// load each results oen through ten. 
    paths = sorted(glob.glob(os.path.join(RESULTS_DIR, "results*.csv")))

    if not paths:
        raise FileNotFoundError(f"no results*.csv found in {RESULTS_DIR}")

    frames = []
    for path in paths:
        df = pd.read_csv(path)

        # check for seed encoded in the file name. not needed but might as well. 
        file_seed = int(os.path.basename(path).lstrip("results").split(".")[0])

        if not (df["seed"] == file_seed).all():
            raise ValueError(f"{path}: seed column doesn't match filename ({file_seed})")

        frames.append(df)

    full = pd.concat(frames, ignore_index=True)

    # If any fiel is missing or has duplicate rows, fail here instead of later on, or worse produce a wrong aggregate. 
    # // graphTypes * V values * fringes * seeds * noOfTrials
    expected_rows = 5 * 13 * 3 * 10 * 10
    if (len (full) != expected_rows): 
        raise ValueError(f"expected {expected_rows} rows, got {len(full)}")

    return full


def aggregateWithinSeed(full: pd.DataFrame) -> pd.DataFrame:
    """Step 1: 10 trials -> 1 median per (graphType, V, seed, fringe)."""

    # decrease key Count should be the same on every trial of the seed
    # If it's not then it means something went wrong, so just stp here. 
    dkc_nunique = full.groupby(GROUP_COLS + ["seed"])["decreaseKeyCount"].nunique()
    if (dkc_nunique != 1).any():
        bad = dkc_nunique[dkc_nunique != 1]
        raise ValueError(f"decreaseKeyCount varies across trials within a seed:\n{bad}")

    # choosing median rather than mean per seed to better guard against any outliers. 
    seed_level = (
        full.groupby(GROUP_COLS + ["seed"])
        .agg(
            median_time_ns=("elaspedTime", "median"),
            decreaseKeyCount=("decreaseKeyCount", "first"),
        )
        .reset_index()
    )
    return seed_level


def aggregateAcrossSeeds(seed_level: pd.DataFrame) -> pd.DataFrame:
    """Combine all the seeds into one row per (graphType, V, Fringe) for the charts"""


    # Mean across the seeds, as the outliers are already handled
    chart_level = (
        seed_level.groupby(GROUP_COLS)
        .agg(
            n_seeds=("seed", "nunique"),
            mean_time_ns=("median_time_ns", "mean"),

            # k33ping the spread heps identify unusually ahrd or easy seeds on the chart. 
            min_time_ns=("median_time_ns", "min"),
            max_time_ns=("median_time_ns", "max"),
            q25_time_ns=("median_time_ns", lambda s: s.quantile(0.25)),
            q75_time_ns=("median_time_ns", lambda s: s.quantile(0.75)),
            mean_decreaseKeyCount=("decreaseKeyCount", "mean"),
            min_decreaseKeyCount=("decreaseKeyCount", "min"),
            max_decreaseKeyCount=("decreaseKeyCount", "max"),
        )
        .reset_index()
    )

    # every group must have 10 seeds. so if any is missing one, then stop here. 
    if (chart_level["n_seeds"] != 10).any():
        bad = chart_level[chart_level["n_seeds"] != 10]
        raise ValueError(f"some (graphType, V, fringe) groups don't have all 10 seeds:\n{bad}")

    # convert into milliseconds for easiers read.
    chart_level["mean_time_ms"] = chart_level["mean_time_ns"] / 1e6
    return chart_level


def main() -> None:
    full = loadAllResults()
    seed_level = aggregateWithinSeed(full)
    chart_level = aggregateAcrossSeeds(seed_level)

    # expecting oen row per graph type, V and fringe. 
    expected_groups = 5 * 13 * 3
    assert len(chart_level) == expected_groups, (
        f"expected {expected_groups} (graphType, V, fringe) rows, got {len(chart_level)}"
    )

    chart_level.to_csv(OUT_PATH, index=False)

    print(f"loaded {len(full)} raw rows from {RESULTS_DIR}")
    print(f"seed-level rows (step 1 output): {len(seed_level)}")
    print(f"chart-level rows (step 2 output): {len(chart_level)}")
    print(f"wrote {OUT_PATH}")

    # jsut to check how easy or hard some particualr seed is pulling ht emean around. 
    print("\nSpread check -- widest (max-min)/mean ratio across seeds per group:")
    chart_level["spread_ratio"] = (
        chart_level["max_time_ns"] - chart_level["min_time_ns"]
    ) / chart_level["mean_time_ns"]
    print(
        chart_level.sort_values("spread_ratio", ascending=False)
        .head(10)[["graphType", "V", "fringe", "mean_time_ms", "spread_ratio"]]
        .to_string(index=False)
    )

    # check if all three frines report the same decreaseKey count on the same graph or not. 
    # small differences are fine, but once again, worth seeing how often it happens. 
    print("\ndecreaseKeyCount agreement across fringes (same graphType, V):")
    dkc_by_fringe = seed_level.pivot_table(
        index=["graphType", "V", "seed"], columns="fringe", values="decreaseKeyCount"
    )
    mismatched = dkc_by_fringe[dkc_by_fringe.nunique(axis=1) != 1]
    print(f"{len(mismatched)} / {len(dkc_by_fringe)} (graphType, V, seed) rows have fringe mismatch")
    if len(mismatched):
        print(mismatched.head(10))


if __name__ == "__main__":
    main()