<script lang="ts">
    import { fade } from 'svelte/transition';

    let stage = 0;

    let part1 = '';
    let part2 = '';
    let sessionId = '';

    let showButton = false;

    $: if (stage === 0) {
        setTimeout(() => (stage = 1), 1000);
    } else if (stage === 1) {
        setTimeout(() => (stage = 2), 1500);
    }

    function handleInput(event: Event & { currentTarget: EventTarget & HTMLInputElement }, part: 'part1' | 'part2') {
        const target = event.currentTarget as HTMLInputElement;
        const value = target.value.replace(/\D/g, ''); // Remove non-digit characters
        
        if (part === 'part1') {
            part1 = value.slice(0, 3);
            if (part1.length === 3) {
                part2 = value.slice(3, 6);
                document.getElementById('part2')?.focus();
            }
        } else if (part === 'part2') {
            part2 = value.slice(0, 3);
            showButton = part2.length === 3;
        }

        sessionId = part1 + part2;
    }

    async function go() {
        console.log("checking key...");
        const res = await fetch(`/api/checkId/` + sessionId, {
            method: "GET"
        });
        if (res.ok) {
            const data = await res.text();
            if (data.toString() === "true") {
                window.location.href = "/session/" + sessionId;
            } else {
                alert("The session you've provided seems not to exist. Please try again, or inform Jaden and Conor.")
            }
        } else {
            alert("Sorry, something went wrong. Please try again in a moment or inform Jaden and Conor.")
        }
    }
</script>

<div class="main">
    {#if stage >= 0}
        <h1 in:fade>Welcome.</h1>
    {/if}

    {#if stage >= 1}
        <h2 in:fade>If you have a partner, they should be seated next to you.</h2>
    {/if}

    {#if stage >= 2}
        <h2 in:fade>Please provide your session key:</h2>
        <div class="session-input" in:fade>
            <input
                type="text"
                id="part1"
                inputmode="numeric"
                pattern="\d*"
                maxlength="3"
                bind:value={part1}
                on:input={(e) => handleInput(e, "part1")}
                placeholder="XXX"
            />
            <span>-</span>
            <input
                type="text"
                id="part2"
                inputmode="numeric"
                pattern="\d*"
                maxlength="3"
                bind:value={part2}
                on:input={(e) => handleInput(e, "part2")}
                placeholder="XXX"
            />
        </div>
    {/if}

    {#if showButton}
        <button in:fade on:click={go}><span>Begin!</span></button>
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

    .session-input {
        display: flex;
        flex-direction: row;
        align-items: center;
        justify-content: center;
        gap: 0.5rem;
        font-size: 2rem;
        margin-bottom: 1rem;
    }

    input[type='text'] {
        width: 4rem;
        text-align: center;
        font-size: 2rem;
        border: 2px solid #ccc;
        border-radius: 0.5rem;
        padding: 0.2rem 0.5rem;
        transition: border-color 0.2s;
        flex-basis: 50%;
    }

    input[type='text']:focus {
        border-color: #32006e;
        outline: none;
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
        content: '\00bb';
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
</style>
