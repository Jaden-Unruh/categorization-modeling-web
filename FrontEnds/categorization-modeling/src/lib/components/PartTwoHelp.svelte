<script>
    import "$lib/helpPages.css";

    export let visible = false;
    export let onClose = () => {};
    export let firstLoad = false;
</script>

{#if visible}
    <div class="overlay" on:click={onClose}>
        <div class="popup" on:click|stopPropagation>
            <button class="close-button" on:click={onClose}>X</button>
            <h2>Part Two</h2>
            {#if firstLoad}
                <p>
                    Nicely done! If you'd like to take a brief break before
                    beginning part two, remain on this page.
                </p>
                <br />
            {/if}
            <p>
                You've enjoyed the delicious feast with the <i>Law-Jishun</i>
                aliens, and as a parting gift, they gave you and your crew a
                large bouquet of local <i>Fil-Ozifean</i>
                flowers. On the journey home, your space ship's botanist has asked
                for help analyzing these flowers.
                <br />
                The <i>Law-Jishuns</i> clarified before you left that each of the
                flowers are either 'Staminate', meaning they contain exclusively male
                reproductive organs, or 'Pistillate', meaning they contain exclusively
                female reproductive organs. However, these organs look nothing like
                their Earthly counterparts. Instead, the botanist believes that certain
                characteristics of the flowers indicate sex. These characteristics
                may include variations in Size, Color, Petal shape, and more.
            </p>
            <br />
            <p>
                You'll be shown images of various flowers the <i>Law-Jishuns</i>
                gave you, and it's up to you to sort them as Staminate and Pistillate.
                After making a choice, you'll receive immediate feedback whether
                you took appropriate action or not. <br /> Your goal is to learn
                what sorts of flowers belong to each sex, and apply this knowledge
                later in the session.
            </p>
            <h3>Example</h3>
            <img
                src="/images/flowers/00110.svg"
                alt="Example Image"
                class="example-image"
            />
            <p>
                In this example, the flower is small, has thorns, is orange, has
                angular petals, and has no leaves.
            </p>
            <button class="letsgo-button" on:click={onClose}>Let's go!</button>
        </div>
    </div>
{/if}
