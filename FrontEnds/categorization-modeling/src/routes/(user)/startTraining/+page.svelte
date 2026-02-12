<script lang="ts">
    import { fade } from "svelte/transition";
    let stage = 0;
    let first1 = "";
    let last1 = "";
    let loading = false;
    let message = "";

    let first2 = "", last2 = "", group = -1, training = true; // yeah I'm being a little lazy to make an identical api call ngl

    $: if (stage === 0) {
        setTimeout(() => (stage = 1), 1000);
    } else if (stage === 1) {
        if (first1.length > 0 && last1.length > 0) stage = 2;
    }

    async function go() {
        loading = true;
        if (first1 === "" || last1 === "") {
            message = "Please enter your first and last name.";
            loading = false;
            return;
        } else {
            message = "";
        }

        let data;
        try {
            const res = await fetch("/api/getKey", {
                method: "POST",
                headers: {"Content-Type": "application/json" },
                body: JSON.stringify({ first1, last1, first2, last2, group, training}),
            });

            data = await res.json();
        } finally {
            loading = false;

            window.location.href = "/session/" + data.assignedKey.replace("-", "");
        }
    }
</script>

<div class="main">
    {#if stage >= 0}
        <h1 in:fade>Welcome.</h1>
    {/if}

    {#if stage >= 1}
        <h2 in:fade>First, please provide your name.</h2>
        <input type="text" id="first" bind:value={first1} placeholder="First" />
        <input type="text" id="last" bind:value={last1} placeholder="Last" />
    {/if}

    {#if stage >= 2}
        <button in:fade on:click={go}><span>Begin!</span></button>
    {/if}

    {#if loading}
        <h3>Loading...</h3>
    {/if}

    {#if message.length > 0}
        <h3>{message}</h3>
    {/if}
</div>

<style>
    .main {
        margin: auto;
        max-width: 60%;
        padding: 1rem;
        border: 2px solid #32006e;
        border-radius: 8px;
        background-color: #e8e3d3;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
    }

    button {
        background-color: #4b2e83;
        color: #e8e3d3;
        display: inline-block;
        border-radius: 4px;
        border: 3px solid #32006e;
        text-align: center;
        font-size: 16px;
        padding: 10px;
        width: 100%;
        transition: all 0.5s;
        cursor: pointer;
        margin: 5px;
        overflow: hidden;
    }

    button:hover {
        background-color: #ffc700;
        color: #32006e;
    }

    button span {
        cursor: pointer;
        display: inline-block;
        position: relative;
        transition: 0.5s;
    }

    button span:after {
        content: "\00bb";
        position: absolute;
        opacity: 0;
        top: 0;
        right: -10px;
        transition: 0.5s;
        color: #32006e;
    }

    button:hover span {
        padding-right: 10px;
    }

    button:hover span:after {
        opacity: 1;
        right: 0;
    }

    input[type="text"] {
        width: 30rem;
        font-size: 1.5rem;
        border: 2px solid #ccc;
        border-radius: 0.5rem;
        padding: 0.2rem 0.5rem;
        transition: border-color 0.2s;
        flex-basis: 50%;
    }

    input[type="text"]:focus {
        border-color: #32006e;
        outline: none;
    }
</style>
