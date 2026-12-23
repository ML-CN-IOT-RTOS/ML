# shared feature code for the specpc project
# both notebooks import this file so the features used for training and the
# features used in the demo always come from the exact same function
# put this file in /content/drive/MyDrive/specpc-machine-learning/

import numpy as np
import pandas as pd

# lookup table column -> pc column
PC_CPU_COLS = {
    'cpuMark': 'pc_cpuMark', 'cores': 'pc_cpu_cores', 'TDP': 'pc_cpu_tdp', 'testDate': 'pc_cpu_year',
    'category': 'pc_cpu_category', 'threads': 'pc_cpu_threads', 'boost_clock_ghz': 'pc_cpu_boost',
    'est_cpuMark': 'pc_est_cpuMark',
}
PC_GPU_COLS = {
    'processing_power_gflops': 'pc_gpu_gflops', 'core_clock_mhz': 'pc_gpu_clock',
    'memory_clock_mhz': 'pc_gpu_mem_clock', 'tdp_watts': 'pc_gpu_tdp', 'launch_year': 'pc_gpu_year',
    'manufacturer': 'pc_gpu_manufacturer', 'vram_gb': 'pc_gpu_vram', 'memory_bus_bit': 'pc_gpu_bus',
    'shaders': 'pc_gpu_shaders', 'est_gflops': 'pc_est_gflops',
}

# lookup table column -> game minimum column
GAME_CPU_COLS = {
    'cpuMark': 'game_min_cpuMark', 'cores': 'game_min_cpu_cores', 'TDP': 'game_min_cpu_tdp',
    'testDate': 'game_min_cpu_year', 'threads': 'game_min_cpu_threads', 'boost_clock_ghz': 'game_min_cpu_boost',
    'est_cpuMark': 'game_est_cpuMark',
}
GAME_GPU_COLS = {
    'processing_power_gflops': 'game_min_gpu_gflops', 'core_clock_mhz': 'game_min_gpu_clock',
    'memory_clock_mhz': 'game_min_gpu_mem_clock', 'tdp_watts': 'game_min_gpu_tdp',
    'launch_year': 'game_min_gpu_year', 'vram_gb': 'game_min_gpu_vram',
    'memory_bus_bit': 'game_min_gpu_bus', 'shaders': 'game_min_gpu_shaders', 'est_gflops': 'game_est_gflops',
}

# text columns that need one hot encoding
CAT_COLS = ['pc_cpu_category', 'pc_gpu_manufacturer']

# (pc column, game column, new diff column)
DIFF_COLS = [
    ('pc_cpu_cores',   'game_min_cpu_cores',   'cpu_cores_diff'),
    ('pc_cpu_year',    'game_min_cpu_year',    'cpu_year_diff'),
    ('pc_gpu_clock',   'game_min_gpu_clock',   'gpu_clock_diff'),
    ('pc_gpu_tdp',     'game_min_gpu_tdp',     'gpu_tdp_diff'),
    ('pc_gpu_year',    'game_min_gpu_year',    'gpu_year_diff'),
    ('pc_cpu_threads', 'game_min_cpu_threads', 'cpu_threads_diff'),
    ('pc_cpu_boost',   'game_min_cpu_boost',   'cpu_boost_diff'),
    ('pc_gpu_vram',    'game_min_gpu_vram',    'gpu_vram_diff'),
    ('pc_gpu_shaders', 'game_min_gpu_shaders', 'gpu_shaders_diff'),
]

# features made from the estimated cpuMark and GFLOPS (data prep 5.1.1)
# the estimates come from raw specs only, every cpu and gpu is estimated by a model that never saw it
EST_COLS = [
    'est_cpu_margin_min', 'est_cpu_margin_rec', 'est_gpu_margin_min', 'est_gpu_margin_rec',
    'ram_margin_min', 'ram_margin_rec', 'vram_margin_min', 'vram_margin_rec',
    'est_weakest_min', 'est_weakest_rec',
    'pc_est_cpu_log', 'pc_est_gpu_log', 'game_est_cpu_log', 'game_est_gpu_log',
]

# final feature list in the same order as master_dataset.csv
# the real cpuMark and gflops are left out on purpose because the label is built from them
BASE_FEATURE_COLS = [
    'pc_cpu_cores', 'pc_cpu_tdp', 'pc_cpu_year', 'pc_cpu_category', 'pc_gpu_clock', 'pc_gpu_mem_clock',
    'pc_gpu_tdp', 'pc_gpu_year', 'pc_gpu_manufacturer', 'pc_ram_gb',
    'game_min_cpu_cores', 'game_min_cpu_tdp', 'game_min_cpu_year', 'game_min_gpu_clock',
    'game_min_gpu_mem_clock', 'game_min_gpu_tdp', 'game_min_gpu_year', 'game_min_ram_gb',
    'cpu_cores_diff', 'cpu_year_diff', 'gpu_clock_diff', 'gpu_tdp_diff', 'gpu_year_diff', 'ram_diff', 'ram_ratio',
    'pc_cpu_threads', 'pc_cpu_boost', 'pc_gpu_vram', 'pc_gpu_bus', 'pc_gpu_shaders',
    'game_min_cpu_threads', 'game_min_cpu_boost', 'game_min_gpu_vram', 'game_min_gpu_bus', 'game_min_gpu_shaders',
    'cpu_threads_diff', 'cpu_boost_diff', 'gpu_vram_diff', 'gpu_shaders_diff',
    'log_cpu_power_ratio', 'log_gpu_power_ratio', 'log_ram_ratio', 'log_vram_ratio', 'min_bottleneck_log',
]
FEATURE_COLS = BASE_FEATURE_COLS + EST_COLS
NUM_COLS = [c for c in FEATURE_COLS if c not in CAT_COLS]


def attach_specs(df, key_col, lookup, col_map):
    # look up each key in the lookup table and add the specs as new renamed columns
    for src, dst in col_map.items():
        df[dst] = df[key_col].map(lookup[src])
    return df


def build_pc(cpu_key, gpu_key, ram_gb, cpu_lookup, gpu_lookup):
    # one row pc table from a cpu key, gpu key and ram amount (used by the demo)
    pc = pd.DataFrame({'pc_cpu_key': [cpu_key], 'pc_gpu_key': [gpu_key], 'pc_ram_gb': [float(ram_gb)]})
    pc = attach_specs(pc, 'pc_cpu_key', cpu_lookup, PC_CPU_COLS)
    pc = attach_specs(pc, 'pc_gpu_key', gpu_lookup, PC_GPU_COLS)
    return pc


def make_pair_features(p, g):
    # p = pc rows, g = game rows, matched by position (row 0 with row 0 and so on)
    # g must have the game_min_* columns and ram_gb (the game minimum ram)
    p = p.reset_index(drop=True)
    g = g.reset_index(drop=True)
    f = pd.DataFrame(index=p.index)

    # raw pc specs and raw game minimum specs
    for col in BASE_FEATURE_COLS:
        if col in p.columns:
            f[col] = p[col]
        elif col in g.columns:
            f[col] = g[col]
    f['game_min_ram_gb'] = g['ram_gb']

    # pc minus game
    for pc_col, game_col, name in DIFF_COLS:
        f[name] = p[pc_col] - g[game_col]
    f['ram_diff'] = p['pc_ram_gb'] - g['ram_gb']
    f['ram_ratio'] = np.clip(p['pc_ram_gb'] / g['ram_gb'], 0, 16.0)

    # power ratios (pc / game) on a log2 scale, capped so one huge ratio cant dominate
    cpu_pr = np.clip((p['pc_cpu_threads'] * p['pc_cpu_boost'])
                     / np.maximum(g['game_min_cpu_threads'] * g['game_min_cpu_boost'], 1.0), 0.05, 16.0)
    gpu_pr = np.clip((p['pc_gpu_shaders'] * p['pc_gpu_clock'])
                     / np.maximum(g['game_min_gpu_shaders'] * g['game_min_gpu_clock'], 1.0), 0.05, 16.0)
    ram_pr = np.clip(p['pc_ram_gb'] / g['ram_gb'], 0.05, 16.0)
    vram_pr = np.clip((p['pc_gpu_vram'] + 0.5) / (g['game_min_gpu_vram'] + 0.5), 0.05, 16.0)

    f['log_cpu_power_ratio'] = np.log2(cpu_pr)
    f['log_gpu_power_ratio'] = np.log2(gpu_pr)
    f['log_ram_ratio'] = np.log2(ram_pr)
    f['log_vram_ratio'] = np.log2(vram_pr)
    # the weakest part of the pc compared to what the game needs
    f['min_bottleneck_log'] = np.minimum.reduce([f['log_cpu_power_ratio'], f['log_gpu_power_ratio'],
                                                 f['log_ram_ratio'], f['log_vram_ratio']])

    # margins from the estimated scores on a log2 scale, 0 = just enough, below 0 = not enough
    # g needs game_rec_* (recommended = minimum x the multiplier from data prep 5.2)
    cpu_min = np.log2(p['pc_est_cpuMark'] / g['game_est_cpuMark'])
    gpu_min = np.log2(p['pc_est_gflops'] / g['game_est_gflops'])
    ram_min = np.log2(p['pc_ram_gb'] / g['ram_gb'])
    cpu_rec = cpu_min - np.log2(g['game_rec_cpuMark'] / g['game_min_cpuMark'])
    gpu_rec = gpu_min - np.log2(g['game_rec_gpu_gflops'] / g['game_min_gpu_gflops'])
    ram_rec = ram_min - np.log2(g['game_rec_ram_gb'] / g['ram_gb'])
    f['est_cpu_margin_min'], f['est_cpu_margin_rec'] = cpu_min, cpu_rec
    f['est_gpu_margin_min'], f['est_gpu_margin_rec'] = gpu_min, gpu_rec
    f['ram_margin_min'], f['ram_margin_rec'] = ram_min, ram_rec
    f['vram_margin_min'] = p['pc_gpu_vram'] - g['game_min_gpu_vram']
    f['vram_margin_rec'] = p['pc_gpu_vram'] - 1.5 * g['game_min_gpu_vram']
    f['est_weakest_min'] = np.minimum.reduce([cpu_min, gpu_min, ram_min])
    f['est_weakest_rec'] = np.minimum.reduce([cpu_rec, gpu_rec, ram_rec])
    f['pc_est_cpu_log'], f['pc_est_gpu_log'] = np.log2(p['pc_est_cpuMark']), np.log2(p['pc_est_gflops'])
    f['game_est_cpu_log'], f['game_est_gpu_log'] = np.log2(g['game_est_cpuMark']), np.log2(g['game_est_gflops'])

    return f[FEATURE_COLS]
