<script lang="ts">
    async function handleStart() {
        window.location.href = "/start";
    }

    async function handleStartTraining() {
        window.location.href = "/startTraining";
    }
</script>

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

<div class="main">
    <h1>Categorization Modeling</h1>
    <p>Welcome to our project. The experiment consists of two parts: first, a short training component, which you'll complete individually. Then, a longer main component, which you'll be asked to complete either alone or with a partner.</p>
    <p>If, at any point in the experiment, screen spacing doesn't look right and you can't see things or reach buttons, try zooming out (⌘/Ctrl and '-').</p>
    <p>When you're ready, select 'Begin Training' below. After you complete the training, see Jaden or Conor to get a Session Key to begin the main component.</p>
    <button on:click={handleStartTraining}><span>Begin Training</span></button>
    <button on:click={handleStart}><span>Begin (with Key)</span></button>
</div>