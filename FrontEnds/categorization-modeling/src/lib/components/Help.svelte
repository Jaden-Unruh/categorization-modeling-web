<script>
    import "$lib/helpPages.css";

    export let visible = false;
    export let onClose = () => {};
</script>

{#if visible}
    <div class="overlay" on:click={onClose}>
        <div class="popup" on:click|stopPropagation>
            <button class="close-button" on:click={onClose}>X</button>
            <h2>Welcome to the Categorization Modeling study!</h2>
            <p>
                You are an astronaut exploring distant planets. You've just
                landed on the planet <i>Fil-Ozifee</i>, and the local aliens (<i
                    >Law-Jishuns</i
                >) are throwing a feast to celebrate your arrival.
                Unfortunately, they don't know human dietary needs very well.
            </p>
            <br />
            <p>
                The <i>Law-Jishun</i> leader, Harry Stoddle, keeps offering you local
                fruits, and it's up to you to determine which fruits you can safely
                eat. The fruits are quite varied - they may differ in Shape, Color,
                Pattern, and more. Some of the fruits will be edible, and others
                will be inedible.
            </p>
            <br />
            <p>
                You'll be shown images of various fruits Harry Stoddle is
                offering, and it's up to you whether to "eat" or "discard" each
                one. After making a choice, you'll receive immediate feedback
                whether you took appropriate action or not. <br />
                Your goal is to learn what sorts of fruits you can safely eat, and
                apply this knowledge later in the session. Try to eat all edible
                fruits, and discard all inedible fruits.
            </p>
            <h3>Example</h3>
            <img
                src="/images/fruit/0101.svg"
                alt="Example Image"
                class="example-image"
            />
            <p>
                In this example, the fruit is Apple-shaped, blue, has no spots,
                and has a stem.
            </p>
            <button class="letsgo-button" on:click={onClose}>Let's go!</button>
        </div>
    </div>
{/if}
